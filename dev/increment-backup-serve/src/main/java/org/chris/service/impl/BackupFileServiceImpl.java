package org.chris.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.jcraft.jsch.ChannelSftp;
import org.chris.cache.Cache;
import org.chris.common.exception.ClientException;
import org.chris.common.exception.ServiceException;
import org.chris.common.page.PageResponse;
import org.chris.common.page.PageUtil;
import org.chris.common.result.Result;
import org.chris.common.result.Results;
import org.chris.common.utils.FileUtils;
import org.chris.common.utils.JSchConnectUtil;
import org.chris.common.utils.compress.GzipCompressUtil;
import org.chris.entity.BackupFile;
import org.chris.entity.request.BackupFileRequest;
import org.chris.mapper.BackupFileMapper;
import org.chris.service.BackupFileService;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.util.UriUtils;

import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

import static org.chris.cache.Cache.FILE_TOTAL_NUM;

/**
 * @description 针对表【backup_file】的数据库操作Service实现
 */
@Service
public class BackupFileServiceImpl extends ServiceImpl<BackupFileMapper, BackupFile>
        implements BackupFileService {

    private final WebClient fastApiWebClient;

    public BackupFileServiceImpl(@Qualifier("fastApiWebClient") WebClient fastApiWebClient) {
        this.fastApiWebClient = fastApiWebClient;
    }

    @Override
    public PageResponse<BackupFile> pageBackupFileV1(BackupFileRequest request, boolean isOrder) {
        long start = System.currentTimeMillis();
        QueryWrapper<BackupFile> queryWrapper = new QueryWrapper<>();
        if (request.getBackupSourceId() != null) {
            queryWrapper.eq("backup_source_id", request.getBackupSourceId());
        }
        if (request.getBackupTargetId() != null) {
            queryWrapper.eq("backup_target_id", request.getBackupTargetId());
        }
        if (!StringUtils.isEmpty(request.getSourceFilePath())) {
            queryWrapper.like("source_file_path", "%" + request.getSourceFilePath() + "%");
        }
        if (!StringUtils.isEmpty(request.getTargetFilePath())) {
            queryWrapper.like("target_file_path", request.getTargetFilePath());
        }
        queryWrapper.orderByDesc("id");
        IPage<BackupFile> page = baseMapper.selectPage(new Page(request.getCurrent(), request.getSize()), queryWrapper);
        System.out.println("分页查询时间：" + (System.currentTimeMillis() - start) + "ms");
        return PageUtil.convert(page);
    }

    @Override
    public PageResponse<BackupFile> pageBackupFileV2(BackupFileRequest request, boolean isOrder) {
        long start = System.currentTimeMillis();
        QueryWrapper<BackupFile> queryWrapper = new QueryWrapper<>();
        if (request.getBackupSourceId() != null) {
            queryWrapper.eq("backup_source_id", request.getBackupSourceId());
        }
        if (request.getBackupTargetId() != null) {
            queryWrapper.eq("backup_target_id", request.getBackupTargetId());
        }
        if (!StringUtils.isEmpty(request.getSourceFilePath())) {
            queryWrapper.like("source_file_path", "%" + request.getSourceFilePath() + "%");
        }
        if (!StringUtils.isEmpty(request.getTargetFilePath())) {
            queryWrapper.like("target_file_path", request.getTargetFilePath());
        }
        queryWrapper.orderByDesc("id");
        Page<BackupFile> page = new Page<>(request.getCurrent(), request.getSize());
        // 关闭总记录数统计
        page.setSearchCount(false);
        IPage<BackupFile> pageResult = baseMapper.selectPage(page, queryWrapper);
        List<BackupFile> backupFileList = pageResult.getRecords();

        PageResponse pageResponse = new PageResponse();
        pageResponse.setRecords(backupFileList);
        pageResponse.setCurrent(request.getCurrent());
        pageResponse.setSize(request.getSize());
        pageResponse.setTotal(Cache.FILE_TOTAL_NUM.get());

        System.out.println("分页查询时间：" + (System.currentTimeMillis() - start) + "ms");
        return pageResponse;
    }

    // 将所有sql包裹在一个事务中执行，避免创建两次SqlSession。设置为只读事务，因为这里没有更新操作
    @Transactional(readOnly = true)
    @Override
    public PageResponse<BackupFile> pageBackupFileV3(BackupFileRequest request, boolean isOrder) {
        long start = System.currentTimeMillis();
        request.setOffset((request.getCurrent() - 1) * request.getSize());
        Long idByOffset = baseMapper.selectIDByOffset((request.getCurrent() - 1) * request.getSize());
        QueryWrapper<BackupFile> queryWrapper = new QueryWrapper<>();
        if (request.getFileName() != null) {
            queryWrapper.like("file_name", "%" + request.getFileName() + "%");
        }
        if (request.getBackupSourceId() != null) {
            queryWrapper.eq("backup_source_id", request.getBackupSourceId());
        }
        if (request.getBackupTargetId() != null) {
            queryWrapper.eq("backup_target_id", request.getBackupTargetId());
        }
        if (!StringUtils.isEmpty(request.getSourceFilePath())) {
            queryWrapper.like("source_file_path", "%" + request.getSourceFilePath() + "%");
        }
        if (!StringUtils.isEmpty(request.getTargetFilePath())) {
            queryWrapper.like("target_file_path", "%" + request.getTargetFilePath() + "%");
        }
        queryWrapper.orderByDesc("id");
        queryWrapper.le("id", idByOffset);
        queryWrapper.last("LIMIT " + request.getSize());
        List<BackupFile> backupFileList = baseMapper.selectList(queryWrapper);

        PageResponse pageResponse = new PageResponse();
        pageResponse.setRecords(backupFileList);
        pageResponse.setCurrent(request.getCurrent());
        pageResponse.setSize(request.getSize());
        pageResponse.setTotal(Cache.FILE_TOTAL_NUM.get());

        System.out.println("分页查询时间：" + (System.currentTimeMillis() - start) + "ms");
        return pageResponse;
    }

    /**
     * 更新缓存中的total值
     */
    @Override
    public void updateTotalCache() {
        Long total = baseMapper.selectCount(new QueryWrapper<BackupFile>().select("id"));
        FILE_TOTAL_NUM.set(total);
    }

    @Override
    public void updateBackupNum(long fileId) {
        baseMapper.updateBackupNum(fileId);
    }

    @Override
    public List<BackupFile> buildTree(Long sourceId) {
        List<BackupFile> fileMessageList = baseMapper
                .selectList(new QueryWrapper<BackupFile>().eq("backup_source_id", sourceId));

        // 找出所有fatherId是0的
        List<BackupFile> rootList = fileMessageList.stream().filter(fileMessage -> fileMessage.getFatherId() == 0)
                .collect(Collectors.toList());

        for (BackupFile root : rootList) {
            searchSon(root, fileMessageList);
        }

        return rootList;
    }

    /**
     * 递归删除一个文件夹下面的所有文件
     *
     * @param removeBackupFileIdList
     */
    @Override
    public void recursionRemoveBackupFile(List<Long> removeBackupFileIdList) {
        // 待删除ID集合中
        List<Long> totalRemoveBackupFileIdList = new ArrayList<>();
        // 递归方法：将文件的子文件id添加到待删除ID集合中
        searchBackupFileSons(removeBackupFileIdList, totalRemoveBackupFileIdList);
        // 批量删除
        if (totalRemoveBackupFileIdList.size() > 0) {
            baseMapper.deleteBatchIds(totalRemoveBackupFileIdList);
        }
    }

    /**
     * 根据数据源ID和父ID查询出所有 fileMessage 数据
     *
     * @param sourceId
     * @param fatherId
     * @return
     */
    @Override
    public List<BackupFile> listChildrenBySourceIdAndFatherId(Long sourceId, Long fatherId) {
        return baseMapper
                .selectList(new QueryWrapper<BackupFile>().eq("backup_source_id", sourceId).eq("father_id", fatherId));
    }

    /**
     * 根据ID对指定的fileMessage进行解压操作，如果是目录，则递归解压其所有子文件
     */
    @Override
    public void unCompress(BackupFile fileMessage, ChannelSftp channelSftp) {

        if (fileMessage.getFileType() == 1 && fileMessage.getIsCompress() == 1) {
            // --if-- 是文件，直接解压
            String targetFilePath = fileMessage.getTargetFilePath().substring(0,
                    fileMessage.getTargetFilePath().lastIndexOf(".")) + fileMessage.getFileSuffix();
            if (channelSftp != null) {
                JSchConnectUtil.decompressOnServer(channelSftp, fileMessage.getTargetFilePath());
            } else {
                File file = new File(fileMessage.getTargetFilePath());
                if (!file.exists()) {
                    throw new ClientException("压缩包丢失，解压失败");
                }
                GzipCompressUtil.unCompressFile(file, targetFilePath);
            }
        } else {
            // --if-- 是目录，解压子文件
            List<BackupFile> sonList = baseMapper
                    .selectList(new QueryWrapper<BackupFile>().eq("father_id", fileMessage.getId()));
            for (BackupFile message : sonList) {
                unCompress(message, channelSftp);
            }
        }
    }

    @Override
    public byte[] downloadUnCompressFile(BackupFile fileMessage) {
        byte[] fileBytes;
        try {
            File file = new File(fileMessage.getTargetFilePath());
            if (!file.exists()) {
                throw new ClientException("压缩包丢失，解压失败");
            }
            fileBytes = FileUtils.getFileBytes(file);
            byte[] compressedBytes = GzipCompressUtil.uncompress(fileBytes);
            return compressedBytes;
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public void updateBatchByIdAndSourceId(List<BackupFile> list) {
        for (BackupFile backupFile : list) {
            baseMapper.update(backupFile, new QueryWrapper<BackupFile>().eq("id", backupFile.getId())
                    .eq("backup_source_id", backupFile.getBackupSourceId()));
        }
    }

    @Override
    public void deleteBackupFileBySourceId(long backupSourceId) {
        baseMapper.deleteBackupFileBySourceId(backupSourceId);
    }

    @Override
    public void deleteBackupFileByTargetId(long backupTargetId) {
        baseMapper.deleteBackupFileByTargetId(backupTargetId);
    }

    @Override
    public Boolean getView(String filePath) {
        try {
            File file = new File(filePath);
            if (!file.exists()) {
                throw new ClientException("本地文件不存在！");
            }
            return true;
        } catch (Exception e) {
            throw new ServiceException("文件分析失败：" + e.getMessage());
        }
    }

    /**
     * 递归方法：将文件的子文件id添加到待删除ID集合中
     *
     * @param removeBackupFileIdList
     * @param totalRemoveBackupFileIdList
     */
    private void searchBackupFileSons(List<Long> removeBackupFileIdList, List<Long> totalRemoveBackupFileIdList) {
        for (Long fileMessageId : removeBackupFileIdList) {
            totalRemoveBackupFileIdList.add(fileMessageId);
            List<Long> fileIdList = baseMapper.selectSonFileIdListByFatherId(fileMessageId);
            searchBackupFileSons(fileIdList, totalRemoveBackupFileIdList);
        }
    }

    /**
     * 找孩子
     *
     * @param father
     * @param fileMessageList
     */
    private void searchSon(BackupFile father, List<BackupFile> fileMessageList) {
        List<BackupFile> sonList = fileMessageList.stream().filter(item -> {
            if (item.getFatherId().equals(father.getId())) {
                return true;
            } else {
                return false;
            }
        }).map(son -> {
            // 继续给儿子寻找孙子
            this.searchSon(son, fileMessageList);
            return son;
        }).collect(Collectors.toList());
        father.setChildren(sonList);
    }

}
