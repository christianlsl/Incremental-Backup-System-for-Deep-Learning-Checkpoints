package org.chris.service.impl;

import cn.hutool.core.date.DateTime;
import cn.hutool.crypto.digest.DigestUtil;
import com.alibaba.fastjson.JSON;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.jcraft.jsch.*;
import lombok.extern.slf4j.Slf4j;
import org.chris.cache.Cache;
import org.chris.common.constant.SystemConstant;
import org.chris.common.enums.SystemParamEnum;
import org.chris.common.enums.WebsocketNoticeEnum;
import org.chris.common.exception.ClientException;
import org.chris.common.exception.ServiceException;
import org.chris.common.utils.JSchConnectUtil;
import org.chris.common.utils.compress.GzipCompressUtil;
import org.chris.controller.BackupController;
import org.chris.controller.WebSocketServer;
import org.chris.entity.*;
import org.chris.mapper.RemoteServerMapper;
import org.chris.service.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.io.*;
import java.nio.channels.FileChannel;
import java.rmi.ServerException;
import java.sql.SQLException;
import java.util.*;
import java.util.Random;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.stream.Collectors;

import static org.chris.service.impl.BackupTaskServiceImpl.setProgress;

@Slf4j
@Service
public class BackupServiceImpl implements BackupService {

    @Autowired
    RemoteServerService remoteServerService;
    /**
     * 批量
     */
    private final int BATCH_SIZE = 1000;

    @Autowired
    private BackupFileHistoryService backupFileHistoryService;
    @Autowired
    private BackupFileService backupFileService;
    @Autowired
    private BackupSourceService backupSourceService;
    @Autowired
    private BackupTargetService backupTargetService;
    @Autowired
    private ThreadPoolExecutor executor;
    @Autowired
    private BackupTaskService backupTaskService;
    @Autowired
    private WebSocketServer webSocketServer;
    @Autowired
    private BackupController backupController;
    @Autowired
    private SysParamService sysParamService;
    @Autowired
    private RemoteServerMapper remoteServerMapper;

    private Random random = new Random();

    /**
     * 对指定的备份源进行备份
     *
     * @param sourceId
     */
    @Override
    public void backupBySourceId(Long sourceId, List<Task> taskList) throws IOException {
        // 更新数据源备份次数
        backupSourceService.updateBackupNum(sourceId);
        // 查询忽略文件和忽略目录
        List<String> ignoreFileList = sysParamService
                .getIgnoreFileOrIgnoreDir(SystemParamEnum.IGNORE_FILE_NAME.getParamName());
        List<String> ignoreDirectoryList = sysParamService
                .getIgnoreFileOrIgnoreDir(SystemParamEnum.IGNORE_DIRECTORY_NAME.getParamName());
        // 执行备份
        CompletableFuture[] futureArr = new CompletableFuture[taskList.size()];
        for (int i = 0; i < taskList.size(); i++) {
            int finalI = i;
            Task task = taskList.get(finalI);
            // backUpByTask(task, ignoreFileList, ignoreDirectoryList);
            futureArr[i] = CompletableFuture.runAsync(() -> {
                try {
                    backUpByTask(task, ignoreFileList, ignoreDirectoryList);
                } catch (IOException e) {
                    throw new ServiceException("备份任务失败：IOException", e);
                } catch (SftpException e) {
                    throw new ServiceException("备份任务失败：SftpException", e);
                } catch (Exception e) {
                    throw new RuntimeException(e);
                }
            }, executor).exceptionally(e -> {
                log.error(e.getMessage());
                // 备份失败（出现异常），移除相应数据源ID
                if (backupController.backupingSourceIDSet.contains(sourceId)) {
                    backupController.backupingSourceIDSet.remove(sourceId);
                }
                Map<String, Object> dataMap = new HashMap<>();
                dataMap.put("code", WebsocketNoticeEnum.BACKUP_ERROR.getCode());
                dataMap.put("message", e.getMessage());
                webSocketServer.sendMessage(JSON.toJSONString(dataMap),
                        WebSocketServer.usernameAndSessionMap.get("Admin"));
                return null;
            });
        }
        CompletableFuture.allOf(futureArr).join();

        // 备份完成，移除相应数据源ID
        if (backupController.backupingSourceIDSet.contains(sourceId)) {
            backupController.backupingSourceIDSet.remove(sourceId);
        }
    }

    /**
     * 根据备份任务来进行备份
     *
     * @param task                备份任务
     * @param ignoreFileList      忽略文件名列表
     * @param ignoreDirectoryList 忽略目录名列表
     */
    private void backUpByTask(Task task, List<String> ignoreFileList, List<String> ignoreDirectoryList)
            throws Exception {
        BackupSource backupSource = task.getSource();
        BackupTarget backupTarget = task.getTarget();
        String targetRootPath = getTargetRootPath(task, backupSource, backupTarget);
        BackupTask backupTask = new BackupTask(backupSource.getRemoteServerId(), backupSource.getRootPath(),
                targetRootPath,
                1, 0, 1L, 0L,
                0, "0.0", "0.0", "------", 0L, new Date());
        backupTaskService.save(backupTask);
        Map<String, Object> dataMap = new HashMap<>();
        dataMap.put("code", WebsocketNoticeEnum.BACKUP_START.getCode());
        dataMap.put("message", WebsocketNoticeEnum.BACKUP_START.getDetail());
        dataMap.put("backupTask", backupTask);
        webSocketServer.sendMessage(JSON.toJSONString(dataMap), WebSocketServer.usernameAndSessionMap.get("Admin"));
        // log.info("任务创建成功，开始备份");

        // 找到备份目录下面的所有文件
        BackupStatistic sta = new BackupStatistic(0, 0, 0, 0, new Date().getTime() / 1000);
        // 获取数据源的统计数据
        long start = System.currentTimeMillis();
        if (backupSource.getIsRemote()) {
            getRemoteStatisticMessage(backupSource.getRootPath(), backupSource.getSourceChannelSftp(), sta);
        } else {
            getStatisticMessage(new File(backupSource.getRootPath()), sta);
        }
        System.out.println("统计总文件数时间：" + (System.currentTimeMillis() - start) + "ms");
        // log.info("当前数据源（id={}）下的总文件数量:{}，总字节数：{}", backupSource.getId(),
        // 更新总文件数、总字节数（减去忽略文件）
        backupTask.setTotalFileNum(sta.totalBackupFileNum);
        backupTask.setTotalByteNum(sta.totalBackupByteNum);

        /// 查询出数据源和备份目标对应的 备份文件信息
        // 查询出当前数据源中所有已经备份过的文件
        QueryWrapper<BackupFile> backupFileQueryWrapper = new QueryWrapper<BackupFile>()
                .eq("backup_source_id", backupSource.getId())
                .eq("father_id", 0L)
                .select("id", "backup_source_id", "backup_target_id", "source_file_path", "target_file_path",
                        "file_name", "backup_num",
                        "source_server_id",
                        "target_server_id");
        if (backupSource.getBackupType() == 0) {
            // 集中备份的时候，根据目标id查询；分散备份的时候，目标id不确定，所以都查询出来
            backupFileQueryWrapper.eq("backup_target_id", backupTarget.getId());
        }
        List<BackupFile> backupFileList = backupFileService.list(backupFileQueryWrapper);

        // 将数据源的数据备份到多个目标目录下面
        sta.second = new Date().getTime() / 1000;

        /// 开始备份
        List<BackupFile> backupFileBuffer1 = new ArrayList<>();
        List<BackupFile> backupFileBuffer2 = new ArrayList<>();
        List<BackupFileHistory> backupFileHistoryBuffer1 = new ArrayList<>();
        List<BackupFileHistory> backupFileHistoryBuffer2 = new ArrayList<>();
        if (backupSource.getIsRemote()) {
            ChannelSftp channelSftp = backupSource.getSourceChannelSftp();
            Vector<ChannelSftp.LsEntry> remoteSonFileArr = channelSftp.ls(backupSource.getRootPath());
            backUpAllFilesOfFatherFile(task, remoteSonFileArr,
                    backupSource, backupTarget, task.getTargetList(), sta,
                    "", backupTask.getId(), backupTask.getCreateTime(),
                    0L, backupFileList, ignoreFileList, ignoreDirectoryList,
                    backupFileBuffer1, backupFileHistoryBuffer1,
                    backupFileBuffer2, backupFileHistoryBuffer2);
        } else {
            // File[] sonFileArr = new File(backupSource.getRootPath()).listFiles();
            backUpAllFilesOfFatherFile(task, new File(backupSource.getRootPath()),
                    backupSource, backupTarget, task.getTargetList(), sta,
                    "", backupTask.getId(), backupTask.getCreateTime(),
                    0L, backupFileList, ignoreFileList, ignoreDirectoryList,
                    backupFileBuffer1, backupFileHistoryBuffer1,
                    backupFileBuffer2, backupFileHistoryBuffer2);
        }

        backupTask.setTotalFileNum(sta.totalBackupFileNum);
        backupTask.setTotalByteNum(sta.totalBackupByteNum);
        // 处理缓冲区中残留数据
        buffer1Process(backupFileBuffer1, backupFileHistoryBuffer1);
        buffer2Process(backupTask.getId(), backupSource, backupFileBuffer2, backupFileHistoryBuffer2);
        /// 备份结束
        if (Cache.STOP_TASK_ID_SET.contains(backupTask.getId())) {
            // --if-- 因为备份任务被暂停才结束的
            Cache.STOP_TASK_ID_SET.remove(backupTask.getId());
        } else {
            // --if-- 备份完成了，修改备份任务的状态为完成
            backupTask.setBackupStatus(2);
            backupTask.setFinishFileNum(sta.getTotalBackupFileNum());
            backupTask.setFinishByteNum(sta.getTotalBackupByteNum());
            backupTask.setEndTime(new Date());
            backupTask.setBackupTime(backupTask.getEndTime().getTime() - backupTask.getCreateTime().getTime());
            backupTask.setCurTargetFilePath("all done");
            backupTaskService.updateById(backupTask);
            setProgress(backupTask);
            // log.info("发送任务消息，通知前端任务备份完成");
            dataMap = new HashMap<>();
            dataMap.put("code", WebsocketNoticeEnum.BACKUP_SUCCESS.getCode());
            dataMap.put("message", WebsocketNoticeEnum.BACKUP_SUCCESS.getDetail());
            dataMap.put("backupTask", backupTask);
            webSocketServer.sendMessage(JSON.toJSONString(dataMap), WebSocketServer.usernameAndSessionMap.get("Admin"));
        }
        // 更新备份文件总数缓存
        backupFileService.updateTotalCache();
    }

    /**
     * 获取备份目标目录
     *
     * @param task
     * @param backupSource
     * @param target
     * @return
     */
    private static String getTargetRootPath(Task task, BackupSource backupSource, BackupTarget target) {
        StringBuilder targetRootPath;
        if (backupSource.getBackupType() == 1) {
            // --if-- 分散备份，将所有备份目标的根路径一起统计起来
            targetRootPath = new StringBuilder("分散备份：\n");
            for (BackupTarget backupTarget : task.getTargetList()) {
                targetRootPath
                        .append(backupTarget.getIsRemote() ? backupTarget.getRemoteServerId() : "")
                        .append("@").append(backupTarget.getTargetRootPath()).append("\n");
            }
        } else {
            targetRootPath = new StringBuilder(target.getTargetRootPath());
        }
        return targetRootPath.toString();
    }

    /**
     * source非远程服务器：将一个 父文件夹 的所有文件 备份到 目标目录中
     *
     * @param backupSource
     * @param backupTarget
     * @param backupStatistic
     * @param middlePath
     */
    private void backUpAllFilesOfFatherFile(Task task, File fatherFile,
            BackupSource backupSource, BackupTarget backupTarget, List<BackupTarget> targetList,
            BackupStatistic backupStatistic, String middlePath,
            Long backupTaskId, Date taskBackupStartTime,
            Long fatherId, List<BackupFile> backupFileList,
            List<String> ignoreFileList, List<String> ignoreDirectoryList,
            List<BackupFile> backupFileBuffer1, List<BackupFileHistory> backupFileHistoryBuffer1,
            List<BackupFile> backupFileBuffer2, List<BackupFileHistory> backupFileHistoryBuffer2) {

        File[] sonFileArr = fatherFile.listFiles();
        HashMap<String, BackupFile> fileIdNameAndBackupFileMap = new HashMap<>();
        if (backupFileList != null) {
            // 存储数据源中存在的文件的名称
            for (BackupFile backupFile : backupFileList) {
                fileIdNameAndBackupFileMap.put(backupFile.getBackupSourceId() + backupFile.getBackupTargetId()
                        + backupFile.getFileName(), backupFile);
            }
        }
        for (File file : sonFileArr) {
            if (Cache.STOP_TASK_ID_SET.contains(backupTaskId)) {
                // --if-- 如果任务被暂停，退出备份，存储当前备份任务的信息
                BackupTask backupTask = new BackupTask();
                backupTask.setId(backupTaskId);
                backupTask.setBackupStatus(4);
                backupTask.setFinishFileNum(backupStatistic.getFinishBackupFileNum());
                backupTask.setFinishByteNum(backupStatistic.getFinishBackupByteNum());
                backupTask.setCurTargetFilePath(file.getName());
                backupTask.setEndTime(new Date());
                backupTask.setBackupTime(backupTask.getEndTime().getTime() - taskBackupStartTime.getTime());
                backupTaskService.updateById(backupTask);
                backupTask.setTotalFileNum(backupStatistic.getTotalBackupFileNum());
                backupTask.setTotalByteNum(backupStatistic.getTotalBackupByteNum());
                setProgress(backupTask);
                backupTask.setBackupSourceRoot(backupSource.getRootPath());
                backupTask.setBackupTargetRoot(backupTarget.getTargetRootPath());
                backupTask.setCreateTime(taskBackupStartTime);
                Map<String, Object> dataMap = new HashMap<>();
                dataMap.put("code", WebsocketNoticeEnum.BACKUP_STOP.getCode());
                dataMap.put("message", WebsocketNoticeEnum.BACKUP_STOP.getDetail());
                dataMap.put("backupTask", backupTask);
                webSocketServer.sendMessage(JSON.toJSONString(dataMap),
                        WebSocketServer.usernameAndSessionMap.get("Admin"));
                break;
            }
            if (!file.exists()) {
                continue;
            }
            if (file.isDirectory()) {
                // --if-- 若是目录，先在目标目录下创建目录，然后递归备份文件
                if (isContainedInIgnoreList(ignoreDirectoryList, file.getName())) {
                    // backupStatistic.totalBackupFileNum--;
                    continue;
                }
                BackupTarget bestBackupTarget = null;
                if (backupSource.getBackupType() == 1) {
                    // --if-- 分散备份
                    // 获取一个最优备份目标目录，可能位于remoteServer
                    bestBackupTarget = getBestBackupTarget(file.length(), targetList);
                } else {
                    bestBackupTarget = backupTarget;
                }
                String targetFilePath = bestBackupTarget.getTargetRootPath() + '/' + middlePath + file.getName();

                // 查询备份文件数据表是否已经包含这个记录
                BackupFile backupFile = fileIdNameAndBackupFileMap
                        .get(backupSource.getId() + bestBackupTarget.getId() + file.getName());
                Long curBackupFileId = backupFile == null ? null : backupFile.getId();

                if (bestBackupTarget.getIsRemote()) {
                    if (!JSchConnectUtil.exists(targetFilePath, bestBackupTarget.getTargetChannelSftp())) {
                        try {
                            JSchConnectUtil.mkdirs(bestBackupTarget.getTargetChannelSftp(), targetFilePath);
                        } catch (Exception e) {
                            throw new ServiceException("创建备份目标目录失败");
                        }
                    }
                } else {
                    File targetFile = new File(targetFilePath);
                    if (!targetFile.exists()) {
                        boolean mkdirs = targetFile.mkdirs();
                        if (!mkdirs) {
                            throw new ServiceException("无法创建目录，可能是权限不够");
                        }
                    }
                }
                List<BackupFile> children = null;
                // if数据库无记录，存储backupFile
                if (curBackupFileId == null) {
                    curBackupFileId = saveBackupFileDir(backupSource, file.getPath(), bestBackupTarget, targetFilePath,
                            fatherId,
                            file.getName(), file.length(), file.listFiles().length > 0 ? 1 : 0,
                            backupSource.getRemoteServerId(), bestBackupTarget.getRemoteServerId());
                } else {
                    // 列出此文件夹下所有子文件
                    children = new ArrayList<>();
                    children.addAll(backupFileService.list(new QueryWrapper<BackupFile>()
                            .eq("backup_source_id", backupSource.getId()).eq("father_id", curBackupFileId)));
                }

                backUpAllFilesOfFatherFile(task, file, backupSource, backupTarget,
                        targetList, backupStatistic,
                        middlePath + file.getName() + '/', backupTaskId, taskBackupStartTime,
                        curBackupFileId, children,
                        ignoreFileList, ignoreDirectoryList,
                        backupFileBuffer1, backupFileHistoryBuffer1,
                        backupFileBuffer2, backupFileHistoryBuffer2);
            } else {
                // --if-- 若是文件，执行备份操作
                if (isContainedInIgnoreList(ignoreFileList, file.getName()) || file.getName().contains(".DS_Store")) {
                    // 跳过忽略的文件和Macos的Finder创建文件
                    backupStatistic.totalBackupFileNum--;
                    backupStatistic.totalBackupByteNum -= file.length();
                    continue;
                }
                try {
                    execSingleFileBackUp(task, backupSource, backupTarget, targetList, file.toString(),
                            backupStatistic, middlePath, backupTaskId, taskBackupStartTime, fatherId,
                            fileIdNameAndBackupFileMap, backupFileBuffer1, backupFileHistoryBuffer1,
                            backupFileBuffer2, backupFileHistoryBuffer2);
                } catch (SQLException | IOException | JSchException | InterruptedException e) {
                    throw new ServiceException("单文件备份失败" + e.getMessage(), e);
                } catch (Exception e) {
                    throw new ServiceException("单文件备份失败" + e.getMessage(), e);
                }
            }
        }
    }

    /**
     * source为远程服务器：将一个 父文件夹 的所有文件 备份到 目标目录中
     *
     * @param backupSource
     * @param backupTarget
     * @param backupStatistic
     * @param middlePath
     */
    private void backUpAllFilesOfFatherFile(Task task, Vector<ChannelSftp.LsEntry> sonFileArr,
            BackupSource backupSource, BackupTarget backupTarget, List<BackupTarget> targetList,
            BackupStatistic backupStatistic, String middlePath,
            Long backupTaskId, Date taskBackupStartTime,
            Long fatherId, List<BackupFile> backupFileList,
            List<String> ignoreFileList, List<String> ignoreDirectoryList,
            List<BackupFile> backupFileBuffer1, List<BackupFileHistory> backupFileHistoryBuffer1,
            List<BackupFile> backupFileBuffer2, List<BackupFileHistory> backupFileHistoryBuffer2) throws SftpException {
        HashMap<String, BackupFile> fileIdNameAndBackupFileMap = new HashMap<>();
        if (backupFileList != null) {
            // 存储数据源中存在的文件的名称
            for (BackupFile backupFile : backupFileList) {
                fileIdNameAndBackupFileMap.put(backupFile.getBackupSourceId() + backupFile.getBackupTargetId()
                        + backupFile.getFileName(), backupFile);
            }
        }
        ChannelSftp sourceChannelSftp = backupSource.getSourceChannelSftp();
        for (ChannelSftp.LsEntry file : sonFileArr) {
            String filePath = backupSource.getRootPath() + "/" + middlePath + file.getFilename();
            Long fileSize = file.getAttrs().getSize();
            if (file.getFilename().equals(".") || file.getFilename().equals("..")) {
                continue;
            }
            if (file.getFilename().equals(".") || file.getFilename().equals("..")) {
                continue;
            }
            if (Cache.STOP_TASK_ID_SET.contains(backupTaskId)) {
                // --if-- 如果任务被暂停，退出备份，存储当前备份任务的信息
                BackupTask backupTask = new BackupTask();
                backupTask.setId(backupTaskId);
                backupTask.setBackupStatus(4);
                backupTask.setFinishFileNum(backupStatistic.getFinishBackupFileNum());
                backupTask.setFinishByteNum(backupStatistic.getFinishBackupByteNum());
                backupTask.setCurTargetFilePath(file.getFilename());
                backupTask.setEndTime(new Date());
                backupTask.setBackupTime(backupTask.getEndTime().getTime() - taskBackupStartTime.getTime());
                backupTaskService.updateById(backupTask);
                backupTask.setTotalFileNum(backupStatistic.getTotalBackupFileNum());
                backupTask.setTotalByteNum(backupStatistic.getTotalBackupByteNum());
                setProgress(backupTask);
                backupTask.setBackupSourceRoot(backupSource.getRootPath());
                backupTask.setBackupTargetRoot(backupTarget.getTargetRootPath());
                backupTask.setCreateTime(taskBackupStartTime);
                Map<String, Object> dataMap = new HashMap<>();
                dataMap.put("code", WebsocketNoticeEnum.BACKUP_STOP.getCode());
                dataMap.put("message", WebsocketNoticeEnum.BACKUP_STOP.getDetail());
                dataMap.put("backupTask", backupTask);
                webSocketServer.sendMessage(JSON.toJSONString(dataMap),
                        WebSocketServer.usernameAndSessionMap.get("Admin"));
                break;
            }
            if (!JSchConnectUtil.exists(filePath, sourceChannelSftp)) {
                continue;
            }
            if (file.getAttrs().isDir()) {
                // --if-- 若是目录，先在目标目录下创建目录，然后递归备份文件
                if (isContainedInIgnoreList(ignoreDirectoryList, file.getFilename())) {
                    // backupStatistic.totalBackupFileNum--;
                    continue;
                }
                BackupFile backupFile = null;
                BackupTarget bestBackupTarget = null;
                if (backupSource.getBackupType() == 1) {
                    // --if-- 分散备份
                    // 获取一个最优备份目标目录，可能位于remoteServer
                    bestBackupTarget = getBestBackupTarget(fileSize, targetList);
                    backupFile = backupFileService.getOne(new QueryWrapper<BackupFile>()
                            .eq("backup_source_id", backupSource.getId()).eq("file_name", file.getFilename()));
                } else {
                    bestBackupTarget = backupTarget;
                    backupFile = fileIdNameAndBackupFileMap
                            .get(backupSource.getId() + bestBackupTarget.getId() + file.getFilename());
                }
                String targetFilePath = bestBackupTarget.getTargetRootPath() + '/' + middlePath + file.getFilename();

                // 查询备份文件数据表是否已经包含这个记录

                Long curBackupFileId = backupFile == null ? null : backupFile.getId();

                if (bestBackupTarget.getIsRemote()) {
                    if (!JSchConnectUtil.exists(targetFilePath, bestBackupTarget.getTargetChannelSftp())) {
                        try {
                            JSchConnectUtil.mkdirs(bestBackupTarget.getTargetChannelSftp(), targetFilePath);
                        } catch (Exception e) {
                            throw new ServiceException("创建备份目标目录失败");
                        }
                    }
                } else {
                    File targetFile = new File(targetFilePath);
                    if (!targetFile.exists()) {
                        boolean mkdirs = targetFile.mkdirs();
                        if (!mkdirs) {
                            throw new ServiceException("无法创建目录，可能是权限不够");
                        }
                    }
                }
                List<BackupFile> children = null;
                // if数据库无记录，存储backupFile
                if (curBackupFileId == null) {
                    curBackupFileId = saveBackupFileDir(backupSource, filePath, bestBackupTarget, targetFilePath,
                            fatherId,
                            file.getFilename(), fileSize,
                            JSchConnectUtil.isFolderEmpty(sourceChannelSftp, filePath) ? 0 : 1,
                            backupSource.getRemoteServerId(), bestBackupTarget.getRemoteServerId());
                } else {
                    // 列出此文件夹下所有子文件
                    children = new ArrayList<>();
                    children.addAll(backupFileService.list(new QueryWrapper<BackupFile>()
                            .eq("backup_source_id", backupSource.getId()).eq("father_id", curBackupFileId)));
                }

                backUpAllFilesOfFatherFile(task, sourceChannelSftp.ls(filePath), backupSource,
                        backupTarget,
                        targetList, backupStatistic,
                        middlePath + file.getFilename() + '/', backupTaskId, taskBackupStartTime,
                        curBackupFileId, children,
                        ignoreFileList, ignoreDirectoryList,
                        backupFileBuffer1, backupFileHistoryBuffer1,
                        backupFileBuffer2, backupFileHistoryBuffer2);
            } else {
                // --if-- 若是文件，执行备份操作
                if (isContainedInIgnoreList(ignoreFileList, file.getFilename())
                        || file.getFilename().contains(".DS_Store")) {
                    // 跳过忽略的文件和Macos的Finder创建文件
                    backupStatistic.totalBackupFileNum--;
                    backupStatistic.totalBackupByteNum -= JSchConnectUtil.getFileSize(sourceChannelSftp, filePath);
                    continue;
                }
                try {
                    execSingleFileBackUp(task, backupSource, backupTarget, targetList, filePath,
                            backupStatistic, middlePath, backupTaskId, taskBackupStartTime, fatherId,
                            fileIdNameAndBackupFileMap, backupFileBuffer1, backupFileHistoryBuffer1,
                            backupFileBuffer2, backupFileHistoryBuffer2);
                } catch (SQLException | IOException | JSchException | InterruptedException e) {
                    throw new ServiceException("单文件备份失败" + e.getMessage(), e);
                } catch (Exception e) {
                    throw new ServiceException("单文件备份失败" + e.getMessage(), e);
                }
            }
        }
    }

    /**
     * 判断 文件或文件夹 在备份时是否被忽略
     *
     * @param ignoreDirectoryList
     * @param fileName
     * @return
     */
    private static boolean isContainedInIgnoreList(List<String> ignoreDirectoryList, String fileName) {
        for (String ignoreDirectory : ignoreDirectoryList) {
            if (fileName.equals(ignoreDirectory)) {
                return true;
            }
        }
        return false;
    }

    /**
     * 存储备份文件夹信息
     */
    private Long saveBackupFileDir(BackupSource backupSource, String sourceFilePath, BackupTarget backupTarget,
            String targetFilePath,
            Long fatherId, String sourceFileName, Long sourceFileLength, int sourceFileIsContainFile,
            Long sourceServerId, Long targetServerId) {
        BackupFile backupFile = new BackupFile();
        backupFile.setBackupSourceId(backupSource.getId());
        // if (backupSource.getBackupType() == 0) {
        backupFile.setBackupTargetId(backupTarget.getId());
        // } else {
        // backupFile.setBackupTargetId(0L);
        // }
        backupFile.setTargetFilePath(targetFilePath);
        backupFile.setSourceFilePath(sourceFilePath);
        backupFile.setSourceServerId(sourceServerId);
        backupFile.setTargetServerId(targetServerId);
        backupFile.setBackupNum(0);
        backupFile.setLastBackupTime(new DateTime());
        backupFile.setFileType(0);
        backupFile.setFileName(sourceFileName);
        // backupFile.setSourceFilePath(sourceFile.getPath());
        // 目录的后缀为空
        backupFile.setFileSuffix(null);
        backupFile.setFileLength(sourceFileLength);
        // backupFile.setFileLengthAfterCompress(0L);
        backupFile.setFatherId(fatherId);
        backupFile.setIsCompress(backupSource.getIsCompress());
        backupFile.setIsContainFile(sourceFileIsContainFile);
        backupFileService.save(backupFile);
        return backupFile.getId();
    }

    /**
     * 执行一个文件的备份
     * 首先判断文件是否已经备份或者是否有所修改，是则进行备份
     *
     * @param source
     * @param target
     * @param backupSourceFilePath
     * @param backupStatistic
     * @param middlePath
     * @throws SQLException
     * @throws IOException
     */
    private void execSingleFileBackUp(Task task, BackupSource source, BackupTarget target,
            List<BackupTarget> targetList, String backupSourceFilePath,
            BackupStatistic backupStatistic, String middlePath,
            Long backupTaskId, Date taskBackupStartTime,
            Long fatherId, HashMap<String, BackupFile> fileIdNameAndBackupFileMap,
            List<BackupFile> backupFileBuffer1, List<BackupFileHistory> backupFileHistoryBuffer1,
            List<BackupFile> backupFileBuffer2, List<BackupFileHistory> backupFileHistoryBuffer2)
            throws Exception {
        // String sourceFileName =
        // backupSourceFilePath.substring(backupSourceFilePath.lastIndexOf('/') + 1);
        String sourceFileName = backupSourceFilePath
                .substring(Math.max(backupSourceFilePath.lastIndexOf('/'), backupSourceFilePath.lastIndexOf('\\')) + 1);
        long sourceFileLength = 0;
        long sourceFileLastModified = 0;

        // 通知前端当前文件路径
        BackupTask backupTask = new BackupTask();
        backupTask.setId(backupTaskId);
        backupTask.setCurTargetFilePath(backupSourceFilePath);
        Map<String, Object> dataMap = new HashMap<>();
        dataMap.put("code", WebsocketNoticeEnum.BACKUP_CURFILE.getCode());
        dataMap.put("message", WebsocketNoticeEnum.BACKUP_CURFILE.getDetail());
        dataMap.put("backupTask", backupTask);
        webSocketServer.sendMessage(JSON.toJSONString(dataMap), WebSocketServer.usernameAndSessionMap.get("Admin"));

        // System.out.println(backupSourceFilePath);
        if (source.getIsRemote()) {
            ChannelSftp sourceChannelSftp = source.getSourceChannelSftp();
            SftpATTRS attrs = sourceChannelSftp.stat(backupSourceFilePath);
            sourceFileLastModified = attrs.getMTime() * 1000L;
            sourceFileLength = JSchConnectUtil.getFileSize(sourceChannelSftp, backupSourceFilePath);
        } else {
            File backupSourceFile = new File(backupSourceFilePath);
            sourceFileLastModified = backupSourceFile.lastModified();
            sourceFileLength = backupSourceFile.length();
        }
        // 直接从字典中获取
        BackupFile backupFileInDatabase = null;
        BackupTarget bestBackupTarget = null;
        if (source.getBackupType() == 1) {
            // --if-- 分散备份
            // 获取一个最优备份目标目录，可能位于remoteServer
            bestBackupTarget = getBestBackupTarget(sourceFileLength, targetList);
            backupFileInDatabase = backupFileService.getOne(new QueryWrapper<BackupFile>()
                    .eq("backup_source_id", source.getId()).eq("file_name", sourceFileName));
        } else {
            bestBackupTarget = target;
            backupFileInDatabase = fileIdNameAndBackupFileMap.get(source.getId() + bestBackupTarget.getId()
                    + sourceFileName);
        }
        if (backupFileInDatabase == null) {
            // --if-- 文件还没有备份过，将其插入到数据库中，并取出id

            // 获取备份目标路径
            String targetFilePath = bestBackupTarget.getTargetRootPath() + '/' + middlePath + sourceFileName;

            // String targetFilePath = getTargetFilePath(source, target, targetList,
            // middlePath, backupSourceFile);

            int isCompress = 0;
            if (isNeedCompress(source)) {
                // --if-- 当数据源设置了压缩，且文件的大小等于10M才进行压缩
                isCompress = 1;
                targetFilePath = updateTargetFilePath(targetFilePath);
            }

            BackupFile backupFile = constructBackupFile(source, backupSourceFilePath, bestBackupTarget, targetFilePath,
                    fatherId, isCompress, sourceFileName, sourceFileLength);
            String md5str;
            if (source.getIsRemote()) {
                md5str = JSchConnectUtil.getFileMd5(source.getSourceChannelSftp(), backupSourceFilePath);
            } else {
                try (FileInputStream sourceFileInputStream = new FileInputStream(backupSourceFilePath)) {
                    md5str = DigestUtil.md5Hex(sourceFileInputStream);
                }
            }
            // 检查文件夹是否存在，并创建
            if (!bestBackupTarget.getIsRemote()) {
                int index = Math.max(targetFilePath.lastIndexOf('/'), targetFilePath.lastIndexOf('\\'));
                String dirPath = targetFilePath.substring(0, index);
                File dir = new File(dirPath);
                if (!dir.exists()) {
                    dir.mkdirs();
                }
            } else {
                JSchConnectUtil.mkdirs(bestBackupTarget.getTargetChannelSftp(), targetFilePath.substring(0,
                        Math.max(targetFilePath.lastIndexOf('/'), targetFilePath.lastIndexOf('\\'))));
            }

            // backupFileId 待定，还不是准确的
            BackupFileHistory backupFileHistory = constructBackupFileHistory(backupSourceFilePath, source.getId(),
                    bestBackupTarget.getId(), targetFilePath, 0L, backupTaskId, new Date(), sourceFileLastModified,
                    sourceFileLength, md5str);
            // long start = System.currentTimeMillis();
            buffer1Process(backupTaskId, backupFile, backupFileHistory, backupFileBuffer1, backupFileHistoryBuffer1,
                    isCompress, source, backupSourceFilePath, targetFilePath, bestBackupTarget);
            // System.out.println("备份文件：" + targetFilePath + " 用时：" +
            // (System.currentTimeMillis() - start) + "ms");
        } else {
            addToBuffer2(backupTaskId,
                    source, backupFileInDatabase,
                    backupFileBuffer2, backupFileHistoryBuffer2);
        }

        // 每隔一秒输出一下拷贝进度
        backupStatistic.finishBackupFileNum++;
        backupStatistic.finishBackupByteNum += sourceFileLength;
        long curTime = System.currentTimeMillis();
        if ((curTime / 1000) != backupStatistic.second) {
            backupStatistic.second = curTime / 1000;
            // // log.info("文件数量：拷贝进度:" + statistic.finishBackupFileNum * 100.0 /
            // statistic.totalBackupFileNum + "% " + statistic.finishBackupFileNum + "/" +
            // statistic.totalBackupFileNum +
            // "； 文件大小：拷贝进度:" + statistic.finishBackupByteNum * 100.0 /
            // statistic.totalBackupByteNum + "% " + statistic.finishBackupByteNum + "/" +
            // statistic.totalBackupByteNum);
            backupTask.setId(backupTaskId);
            backupTask.setBackupStatus(1);
            backupTask.setTotalFileNum(backupStatistic.totalBackupFileNum);
            backupTask.setTotalByteNum(backupStatistic.totalBackupByteNum);
            backupTask.setFinishFileNum(backupStatistic.finishBackupFileNum);
            backupTask.setFinishByteNum(backupStatistic.finishBackupByteNum);
            // backupTask.setCurTargetFilePath(backupSourceFilePath);
            backupTask.setBackupTime(curTime - taskBackupStartTime.getTime());
            backupTaskService.updateById(backupTask);
            backupTask.setBackupSourceRoot(source.getRootPath());
            backupTask.setBackupTargetRoot(getTargetRootPath(task, source, target));
            backupTask.setSourceServerId(source.getRemoteServerId());

            // backupTask.setTotalFileNum(backupStatistic.totalBackupFileNum);
            // backupTask.setTotalByteNum(backupStatistic.totalBackupByteNum);
            backupTask.setCreateTime(taskBackupStartTime);
            setProgress(backupTask);
            // log.info("发送任务消息，通知前端备份进度变化");
            // Map<String, Object> dataMap = new HashMap<>();
            dataMap.clear();
            dataMap.put("code", WebsocketNoticeEnum.BACKUP_PROCESS.getCode());
            dataMap.put("message", WebsocketNoticeEnum.BACKUP_PROCESS.getDetail());
            dataMap.put("backupTask", backupTask);
            webSocketServer.sendMessage(JSON.toJSONString(dataMap), WebSocketServer.usernameAndSessionMap.get("Admin"));
        }
    }

    /**
     * 判断是否对文件进行压缩
     */
    private static boolean isNeedCompress(BackupSource source) {
        return source.getIsCompress() == 1;
    }
    // private static boolean isNeedCompress(BackupSource source, File
    // backupSourceFile) {
    // return source.getIsCompress() == 1 && backupSourceFile.length() <= 10 * 1024
    // * 1024;
    // }

    /**
     * 为目标路径添加压缩后缀
     *
     * @param targetFilePath
     * @return
     */
    private static String updateTargetFilePath(String targetFilePath) {
        if (targetFilePath.lastIndexOf(".") == -1) {
            // --if-- 文件本身无后缀，直接添加压缩后缀
            targetFilePath += SystemConstant.ZIP_SUFFIX;
        } else {
            // --if-- 文件本身有后缀，则删除原后缀，再换上压缩后缀
            targetFilePath = targetFilePath.substring(0, targetFilePath.lastIndexOf(".")) + SystemConstant.ZIP_SUFFIX;
        }
        return targetFilePath;
    }

    /**
     * 处理还没有存储到数据库中的备份文件， 这些备份文件 百分之百 是没有进行备份的
     * 1. 将其进行备份
     * 2. 直接给这些备份文件添加备份记录
     *
     * @param backupFile
     * @param backupFileBuffer1
     */
    private void buffer1Process(Long backupTaskId, BackupFile backupFile, BackupFileHistory backupFileHistory,
            List<BackupFile> backupFileBuffer1, List<BackupFileHistory> backupFileHistoryBuffer1,
            int isCompress, BackupSource source, String backupSourceFilePath, String targetFilePath,
            BackupTarget target) {
        // 执行文件备份
        try {
            execBackupSingleFile(backupTaskId, isCompress, source.getSourceChannelSftp(), target.getTargetChannelSftp(),
                    backupSourceFilePath, targetFilePath);
            backupFileBuffer1.add(backupFile);
            backupFileHistoryBuffer1.add(backupFileHistory);
        } catch (Exception e) {
            throw new ServiceException("buffer1Process失败", e);
        }

        if (backupFileBuffer1.size() > this.BATCH_SIZE) {
            buffer1Process(backupFileBuffer1, backupFileHistoryBuffer1);
        }
    }

    private void buffer1Process(List<BackupFile> backupFileBuffer1, List<BackupFileHistory> backupFileHistoryBuffer1) {
        backupFileService.saveBatch(backupFileBuffer1);
        for (int i = 0; i < backupFileHistoryBuffer1.size(); i++) {
            backupFileHistoryBuffer1.get(i).setBackupFileId(backupFileBuffer1.get(i).getId());
        }
        // 批量存储备份历史记录
        backupFileHistoryService.saveBatch(backupFileHistoryBuffer1);
        backupFileHistoryBuffer1.clear();
        backupFileBuffer1.clear();
    }

    private void addToBuffer2(Long backupTaskId, BackupSource backupSource, BackupFile backupFileInDatabase,
            List<BackupFile> backupFileBuffer2, List<BackupFileHistory> backupFileHistoryBuffer2) throws Exception {
        backupFileBuffer2.add(backupFileInDatabase);
        if (backupFileBuffer2.size() >= this.BATCH_SIZE) {
            buffer2Process(backupTaskId, backupSource, backupFileBuffer2, backupFileHistoryBuffer2);
        }
    }

    /**
     * 处理已经备份过的文件，如果文件被修改过，就执行备份
     *
     * @param backupTaskId
     * @param backupSource
     * @param backupFileBuffer2
     * @param backupFileHistoryBuffer2
     * @throws IOException
     */
    private void buffer2Process(Long backupTaskId, BackupSource backupSource,
            List<BackupFile> backupFileBuffer2, List<BackupFileHistory> backupFileHistoryBuffer2) throws Exception {
        long sourceFileLength = 0;
        long sourceFileLastModified = 0;
        String md5str;
        List<BackupFile> updateBackupFileBuffer = new ArrayList<>();
        List<Long> backupFileIdList = backupFileBuffer2.stream().map(item -> {
            return item.getId();
        }).collect(Collectors.toList());

        // 获取这些备份文件对应的备份历史记录
        Map<Long, BackupFileHistory> fileIdAndFileHistoryMap = new HashMap<>();
        List<BackupFileHistory> historyList = backupFileHistoryService
                .listLastBackupHistoryByBackupFileIdList(backupFileIdList);
        for (BackupFileHistory fileHistory : historyList) {
            fileIdAndFileHistoryMap.put(fileHistory.getBackupFileId(), fileHistory);
        }

        for (BackupFile backupFile : backupFileBuffer2) {
            md5str = null;
            String sourceFilePath = backupFile.getSourceFilePath();
            // 获取备份目标路径
            String targetFilePath = backupFile.getTargetFilePath();
            if (backupSource.getIsRemote()) {
                ChannelSftp sourceChannelSftp = backupSource.getSourceChannelSftp();
                SftpATTRS attrs = sourceChannelSftp.stat(sourceFilePath);
                sourceFileLastModified = attrs.getMTime() * 1000L;
                sourceFileLength = JSchConnectUtil.getFileSize(sourceChannelSftp, sourceFilePath);
            } else {
                File backupSourceFile = new File(sourceFilePath);
                sourceFileLastModified = backupSourceFile.lastModified();
                sourceFileLength = backupSourceFile.length();
            }
            ChannelSftp targetChannelSftp = null;
            FileInputStream sourceFileInputStream = null;
            boolean isNeedBackup = true;
            BackupFileHistory fileHistory = fileIdAndFileHistoryMap.get(backupFile.getId());
            if (backupFile.getTargetServerId() != null) {
                targetChannelSftp = JSchConnectUtil
                        .getChannelSftp(backupTargetService.getById(backupFile.getBackupTargetId()));
            }

            int isCompress = 0;
            if (isNeedCompress(backupSource)) {
                // --if-- 当数据源设置了压缩，且文件的大小等于10M才进行压缩
                isCompress = 1;
                targetFilePath = updateTargetFilePath(targetFilePath);
            }

            if (fileHistory != null) {
                long lastModify = fileHistory.getModifyTime();
                long fileSize = fileHistory.getFileSize();
                String historyMD5 = fileHistory.getMd5();
                if (lastModify == sourceFileLastModified && fileSize == sourceFileLength) {
                    // 如果文件的 修改时间 和 文件大小 都和数据库中的对应，认为文件没有被修改，无需备份
                    isNeedBackup = false;
                }
                // 如果修改时间不一样，文件大小一样，追加校验一次hash，如果hash一样，则更新修改时间，不执行备份
                if (lastModify != sourceFileLastModified && fileSize == sourceFileLength) {
                    // 只要输入一样，输出的MD5码就是一样的，如果md5一样，不执行备份
                    if (backupSource.getIsRemote()) {
                        md5str = JSchConnectUtil.getFileMd5(backupSource.getSourceChannelSftp(), sourceFilePath);
                    } else {
                        sourceFileInputStream = new FileInputStream(sourceFilePath);
                        md5str = DigestUtil.md5Hex(sourceFileInputStream);
                    }
                    if (md5str.equals(historyMD5)) {
                        // 替换文件的修改时间
                        BackupFileHistory history = BackupFileHistory.builder()
                                .id(fileHistory.getId())
                                .modifyTime(sourceFileLastModified)
                                .build();
                        history.setBackupSourceId(backupSource.getId());
                        updateBackupFileHistory(history, backupFileHistoryBuffer2);
                        isNeedBackup = false;
                    }
                }
            } else {
                fileHistory = backupFileHistoryService.getLastBackupHistory(backupFile.getId());
            }

            if (isNeedBackup == false) {
                // --if-- 判断备份目标目录中没有文件，也要备份过去
                if (backupFile.getTargetServerId() == null) {
                    File file = new File(targetFilePath);
                    if (!file.exists()) {
                        isNeedBackup = true;
                    }
                } else {
                    if (!JSchConnectUtil.exists(targetFilePath, targetChannelSftp)) {
                        isNeedBackup = true;
                    }
                }
            }

            if (isNeedBackup) {
                Date startDate = new Date();
                try {
                    // 检查目标目录的文件对应的目录是否存在，不存在则创建（有可能文件被备份到目标目录之后，目标目录的文件夹被删除）
                    if (backupFile.getTargetServerId() == null) {
                        int index = Math.max(targetFilePath.lastIndexOf('/'), targetFilePath.lastIndexOf('\\'));
                        String dirPath = targetFilePath.substring(0, index);
                        File dir = new File(dirPath);
                        if (!dir.exists()) {
                            dir.mkdirs();
                        }
                    } else {
                        JSchConnectUtil.mkdirs(targetChannelSftp, targetFilePath.substring(0,
                                Math.max(targetFilePath.lastIndexOf('/'), targetFilePath.lastIndexOf('\\'))));
                    }

                    try {
                        execBackupSingleFile(backupTaskId, isCompress, backupSource.getSourceChannelSftp(),
                                targetChannelSftp,
                                backupFile.getSourceFilePath(), targetFilePath);
                    } catch (Exception e) {
                        throw new ServerException("备份失败", e);
                    }

                    if (md5str == null) {
                        if (backupSource.getIsRemote()) {
                            md5str = JSchConnectUtil.getFileMd5(backupSource.getSourceChannelSftp(), sourceFilePath);
                        } else {
                            sourceFileInputStream = new FileInputStream(sourceFilePath);
                            md5str = DigestUtil.md5Hex(sourceFileInputStream);
                        }
                    }
                    /// 保存文件备份历史
                    BackupFileHistory history = BackupFileHistory.builder()
                            .modifyTime(sourceFileLastModified)
                            .fileSize(sourceFileLength)
                            .backupStartTime(startDate)
                            .backupEndTime(new Date())
                            .md5(md5str)
                            .backupTaskId(backupTaskId)
                            .build();
                    if (fileHistory != null) {
                        history.setId(fileHistory.getId());
                    }
                    history.setBackupSourceId(backupSource.getId());
                    updateBackupFileHistory(history, backupFileHistoryBuffer2);

                    /// 更新文件信息
                    BackupFile newBackupFile = new BackupFile();
                    newBackupFile.setId(backupFile.getId());
                    // 文件的大小可能会改变
                    newBackupFile.setFileLength(sourceFileLength);
                    // 更新文件压缩后的字节数大小
                    if (isCompress == 1) {
                        long length = 0;
                        if (backupFile.getTargetServerId() == null) {
                            File targetFile = new File(targetFilePath);
                            length = targetFile.length();
                        } else {
                            assert targetChannelSftp != null;
                            length = JSchConnectUtil.getFileSize(targetChannelSftp, targetFilePath);
                        }
                        newBackupFile.setFileLengthAfterCompress(length);
                    }
                    // 本来可以压缩的文件，修改之后可能不再可以压缩，因为空间可能变大
                    newBackupFile.setIsCompress(isCompress);
                    // 更新文件的备份次数
                    int backupNum = backupFile.getBackupNum();
                    newBackupFile.setBackupNum(++backupNum);
                    // 修改文件的上次备份时间
                    newBackupFile.setLastBackupTime(new Date());
                    updateBackupFileBuffer.add(newBackupFile);

                } catch (Exception e) {
                    log.error("文件备份出错");
                    e.printStackTrace();
                }
            }
            if (sourceFileInputStream != null) {
                sourceFileInputStream.close();
            }
        }

        // 批量更新备份文件信息
        if (updateBackupFileBuffer.size() > 0) {
            backupFileService.updateBatchById(updateBackupFileBuffer);
        }

        backupFileBuffer2.clear();
    }

    /**
     * 根据已有信息，构建BackupFile对象
     */
    private static BackupFile constructBackupFile(BackupSource source, String sourceFilePath, BackupTarget target,
            String targetFilePath,
            Long fatherId, int isCompress, String SourceFileName, long SourceFileLength) {
        BackupFile backupFile = new BackupFile();
        backupFile.setBackupSourceId(source.getId());
        backupFile.setBackupTargetId(target.getId());
        // ourceFilePath.replace("\\", "\\\\").replace("'", "\\'")
        backupFile.setSourceFilePath(sourceFilePath);
        backupFile.setTargetFilePath(targetFilePath);
        backupFile.setBackupNum(1);
        backupFile.setLastBackupTime(new DateTime());
        backupFile.setFileType(1);
        backupFile.setFileName(SourceFileName);
        // 目录的后缀为空
        if (SourceFileName.contains(".")) {
            String suffix = SourceFileName.substring(SourceFileName.lastIndexOf("."));
            if (suffix.length() > 30) {
                // log.info("后缀太长：" + suffix);
                suffix = "后缀太长";
            }
            backupFile.setFileSuffix(suffix);
        } else {
            backupFile.setFileSuffix("该文件无后缀");
        }
        backupFile.setFileLength(SourceFileLength);
        backupFile.setFatherId(fatherId);
        backupFile.setIsCompress(isCompress);
        backupFile.setIsContainFile(0);
        return backupFile;
    }

    // /**
    // * 组装完整的备份目标路径
    // *
    // * @param source
    // * @param target
    // * @param targetList
    // * @param middlePath
    // * @param backupSourceFile
    // * @return
    // */
    // private String getTargetFilePath(BackupSource source, BackupTarget target,
    // List<BackupTarget> targetList,
    // String middlePath, File backupSourceFile){
    // String targetFilePath;
    // if (source.getBackupType() == 0) {
    // // --if-- 集中备份
    // targetFilePath = getTargetPath(backupSourceFile, target, middlePath);
    // } else {
    // // --if-- 分散备份
    // // 获取一个备份目标目录
    // BackupTarget bestBackupTarget =
    // getBestBackupTarget(backupSourceFile.length(), targetList);
    // targetFilePath = bestBackupTarget.getTargetRootPath() + File.separator +
    // backupSourceFile.getName();
    // }
    // return targetFilePath;
    // }

    /**
     * 执行 单个文件 的拷贝
     */
    private void execBackupSingleFile(Long backupTaskId, int isCompress, ChannelSftp sourceChannelSftp,
            ChannelSftp targetChannelSftp,
            String sourceFilePath, String targetFilePath) throws Exception {
        // 通知前端当前文件路径
        BackupTask backupTask = new BackupTask();
        backupTask.setId(backupTaskId);
        backupTask.setCurTargetFilePath(sourceFilePath);
        Map<String, Object> dataMap = new HashMap<>();
        dataMap.put("code", WebsocketNoticeEnum.BACKUP_CURFILE.getCode());
        dataMap.put("message", WebsocketNoticeEnum.BACKUP_CURFILE.getDetail());
        dataMap.put("backupTask", backupTask);
        webSocketServer.sendMessage(JSON.toJSONString(dataMap), WebSocketServer.usernameAndSessionMap.get("Admin"));
        try {
            if (isCompress == 1) {
                // 对文件进行压缩
                if (sourceChannelSftp == null) {
                    if (targetChannelSftp == null) {
                        GzipCompressUtil.compressFile(new File(sourceFilePath), targetFilePath);
                    } else {
                        JSchConnectUtil.uploadFile(targetChannelSftp, targetFilePath, sourceFilePath);
                        JSchConnectUtil.compressOnServer(targetChannelSftp, targetFilePath);
                    }
                } else {
                    if (targetChannelSftp == null) {
                        JSchConnectUtil.downloadFile(sourceChannelSftp, sourceFilePath, targetFilePath);
                        GzipCompressUtil.compressFile(new File(targetFilePath), targetFilePath);
                    } else {
                        JSchConnectUtil.transfer(sourceChannelSftp, targetChannelSftp, sourceFilePath, targetFilePath);
                        JSchConnectUtil.compressOnServer(targetChannelSftp, targetFilePath);
                    }
                }
            } else {
                // 直接拷贝
                if (sourceChannelSftp == null) {
                    if (targetChannelSftp == null) {
                        backupWithFileChannel(new File(sourceFilePath), new File(targetFilePath));
                    } else {
                        JSchConnectUtil.uploadFile(targetChannelSftp, targetFilePath, sourceFilePath);
                    }
                } else {
                    if (targetChannelSftp == null) {
                        JSchConnectUtil.downloadFile(sourceChannelSftp, sourceFilePath, targetFilePath);
                    } else {
                        JSchConnectUtil.transfer(sourceChannelSftp, targetChannelSftp, sourceFilePath, targetFilePath);
                    }
                }
            }
            // // log.info("备份文件成功，从" + sourceFilePath + " 到 " + targetFilePath);
        } catch (Exception e) {
            throw new Exception("execBackupSingleFile失败：" + e.getMessage());
            // // log.info("备份文件失败，从" + sourceFilePath + " 到 " + targetFilePath);
            // return false;
        }
        // return true;
    }

    /**
     * 构建历史记录对象
     *
     * @param sourceFilePath
     * @param sourceId
     * @param targetId
     * @param targetFilePath
     * @param backupFileId
     * @param backupTaskId
     * @param start
     * @param lastModified
     * @param size
     * @param md5str
     * @return
     */
    private static BackupFileHistory constructBackupFileHistory(String sourceFilePath, Long sourceId, Long targetId,
            String targetFilePath, Long backupFileId, Long backupTaskId, Date start, Long lastModified,
            Long size, String md5str) {
        BackupFileHistory history = BackupFileHistory.builder()
                .backupSourceId(sourceId)
                .backupFileId(backupFileId)
                .modifyTime(lastModified)
                .fileSize(size)
                .backupStartTime(start)
                .backupEndTime(new Date())
                .backupSourceFilePath(sourceFilePath)
                .backupTargetFilePath(targetFilePath)
                .backupTargetRootId(targetId)
                .md5(md5str)
                .backupTaskId(backupTaskId)
                .build();
        return history;
    }

    /**
     * 批量存储备份历史记录
     *
     * @param history
     * @param buffer
     */
    private void updateBackupFileHistory(BackupFileHistory history, List<BackupFileHistory> buffer) {
        buffer.add(history);
        if (buffer.size() >= BATCH_SIZE) {
            backupFileHistoryService.updateBatch(buffer);
            buffer.clear();
        }
    }

    /**
     * 将 source 备份到 target
     *
     * @param source
     * @param target
     * @throws IOException
     */
    private static void backupWithFileChannel(File source, File target) throws IOException {
        if (!source.exists()) {
            log.error("备份源文件不存在");
            return;
        }
        try (FileInputStream fis = new FileInputStream(source);
                FileOutputStream fos = new FileOutputStream(target);
                FileChannel inputChannel = fis.getChannel();
                FileChannel outputChannel = fos.getChannel()) {
            outputChannel.transferFrom(inputChannel, 0, inputChannel.size());
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    /**
     * 获取一个目录下面的统计信息
     * 1. 需要备份的文件数量
     * 2. 需要备份的字节数量
     *
     * @param file
     * @param sta  用来存储统计信息
     */
    private void getStatisticMessage(File file, BackupStatistic sta) {
        File[] fileArr = file.listFiles();
        for (File f : fileArr) {
            if (f.isDirectory()) {
                // --if-- 若是目录，则递归统计该目录下的文件数量
                getStatisticMessage(f, sta);
            } else {
                // --if-- 若是文件，添加到文件夹中
                sta.totalBackupFileNum++;
                sta.totalBackupByteNum += f.length();
            }
        }
    }

    /**
     * 获取一个远程服务器目录下面的统计信息
     * 1. 需要备份的文件数量
     * 2. 需要备份的字节数量
     *
     * @param filePath    服务器文件路径
     * @param channelSftp sftp
     * @param sta         用来存储统计信息
     */
    private void getRemoteStatisticMessage(String filePath, ChannelSftp channelSftp, BackupStatistic sta)
            throws SftpException {
        Vector<ChannelSftp.LsEntry> fileList = channelSftp.ls(filePath);
        for (ChannelSftp.LsEntry file : fileList) {
            if (file.getFilename().equals(".") || file.getFilename().equals("..")) {
                continue;
            }
            if (file.getFilename().equals(".") || file.getFilename().equals("..")) {
                continue;
            }
            if (file.getAttrs().isDir()) {
                // --if-- 若是目录，则递归统计该目录下的文件数量
                getRemoteStatisticMessage(filePath + "/" + file.getFilename(), channelSftp, sta);
            } else {
                // --if-- 若是文件，添加到文件夹中
                sta.totalBackupFileNum++;
                sta.totalBackupByteNum += file.getAttrs().getSize();
            }
        }
    }

    /**
     * 检查 备份源目录是否存在 和 准备好备份目标目录
     *
     * @param sourceId
     */
    @Override
    public List<Task> checkSourceAndTarget(Long sourceId) throws ServerException {
        BackupSource source = backupSourceService.getById(sourceId);
        if (source == null) {
            throw new ClientException("id对应备份源信息不存在于数据库中");
        }
        if (source.getIsRemote()) {
            // RemoteServer remoteServer =
            // remoteServerService.getById(source.getRemoteServerId());
            Session sourceSession = JSchConnectUtil.getSession(source);
            ChannelSftp channelSftp = JSchConnectUtil.getChannelSftp(sourceSession);
            source.setSourceSession(sourceSession);
            source.setSourceChannelSftp(channelSftp);
            if (!JSchConnectUtil.isDir(source.getRootPath(), channelSftp)) {
                throw new ClientException("数据源根路径不是一个目录，而是一个文件，请检查路径是否正确");
            }
        } else {
            File sourceFile = new File(source.getRootPath());
            if (!sourceFile.exists()) {
                throw new ServiceException("备份源目录不存在，请检查备份源是否被删除");
            }
        }

        // 查询备份源对应的所有 备份目标目录 准备好相关的目录
        List<BackupTarget> backupTargetList = backupTargetService
                .list(new QueryWrapper<BackupTarget>().eq("backup_source_id", source.getId()));
        if (backupTargetList.size() == 0) {
            throw new ClientException("没有为 备份源 配置 备份目标目录，请先配置 备份目标目录");
        }
        // 存储不正常的目标目录
        List<BackupTarget> unNormalTargetList = new ArrayList<>();
        for (BackupTarget backupTarget : backupTargetList) {
            if (backupTarget.getIsRemote()) {
                Session targetSession = JSchConnectUtil.getSession(backupTarget);
                ChannelSftp channelSftp = JSchConnectUtil.getChannelSftp(targetSession);
                try {
                    JSchConnectUtil.mkdirs(channelSftp, backupTarget.getTargetRootPath());
                } catch (Exception e) {
                    unNormalTargetList.add(backupTarget);
                    throw new ClientException("创建目录失败：", e);
                }
                backupTarget.setTargetSession(targetSession);
                backupTarget.setTargetChannelSftp(channelSftp);
            } else {
                File file = new File(backupTarget.getTargetRootPath());
                if (!file.exists()) {
                    boolean mkdir = file.mkdirs();
                    if (!mkdir) {
                        unNormalTargetList.add(backupTarget);
                        throw new ServiceException("目标目录创建失败，请检查备份目标磁盘是否正常连接电脑");
                    }
                }
            }
        }
        backupTargetList.removeAll(unNormalTargetList);
        if (backupTargetList.size() == 0) {
            // --if-- 如果当前数据源没有一个备份目标目录正常，则将当前数据源从正在备份的备份源列表中移除
            if (backupController.backupingSourceIDSet.contains(sourceId)) {
                backupController.backupingSourceIDSet.remove(sourceId);
            }
            return new ArrayList<>();
        }

        List<Task> taskList = null;
        if (source.getBackupType() == 0) {
            taskList = backupTargetList.stream().map(item -> {
                return new Task(source, item, null);
            }).collect(Collectors.toList());
        } else if (source.getBackupType() == 1) {
            Task task = new Task(source, null, backupTargetList);
            taskList = new ArrayList<>();
            taskList.add(task);
        }
        return taskList;
    }

    /**
     * 获取一个有效的目标目录
     * 如果有多个目标目录，则选择剩余空间最大的目录
     *
     * @param needSpace
     * @return
     */
    private BackupTarget getBestBackupTarget(long needSpace, List<BackupTarget> targetList) {
        List<BackupTarget> bestTargetList = new ArrayList<>();
        long maxSpace = 0;
        // 找到剩余空间足够且最大的那个目录
        for (BackupTarget backupTarget : targetList) {
            Long usableSpace = null;
            if (backupTarget.getIsRemote()) {
                ChannelSftp targetChannelSftp = backupTarget.getTargetChannelSftp();
                try {
                    usableSpace = JSchConnectUtil.getUsableSpace(targetChannelSftp, backupTarget.getTargetRootPath());
                } catch (Exception e) {
                    throw new ClientException("获取服务器usableSpace失败");
                }
            } else {
                File file = new File(backupTarget.getTargetRootPath());
                usableSpace = file.getUsableSpace();
            }
            if (usableSpace > needSpace && usableSpace > maxSpace) {
                maxSpace = usableSpace;
                bestTargetList.clear();
                bestTargetList.add(backupTarget);
            } else if (usableSpace > needSpace && usableSpace == maxSpace) {
                bestTargetList.add(backupTarget);
            }
        }
        if (bestTargetList.size() == 0) {
            throw new ServiceException("所有备份目标目录下面都没有足够的空间，无法再执行备份");
        }
        return bestTargetList.get(random.nextInt(bestTargetList.size()));
    }

}
