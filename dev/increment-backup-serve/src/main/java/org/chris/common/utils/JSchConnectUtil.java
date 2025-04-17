package org.chris.common.utils;

import com.jcraft.jsch.*;
import org.apache.commons.lang3.StringUtils;
import org.chris.common.exception.ClientException;
import org.chris.common.exception.ServiceException;
import org.chris.entity.BackupSource;
import org.chris.entity.BackupTarget;
import org.chris.entity.ClearStatistic;
import org.chris.entity.RemoteServer;
import org.chris.entity.request.RemoteServerRequest;
import org.chris.service.RemoteServerService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.io.*;
import java.util.*;
import java.util.concurrent.locks.Lock;
import java.util.concurrent.locks.ReentrantLock;

/**
 * <p>
 * JSch工具类
 * </p>
 * <li>交给spring管理：每个使用的地方都是单例，都是单独的这个类。（new 也可以）</li>
 * <li>所有方法都没有关闭（连接、会话），需要使用方自己关闭</li>
 */
@Component
public class JSchConnectUtil {

    private static RemoteServerService remoteServerService;

    // 添加锁对象，用于同步Session和ChannelSftp的操作
    private static final Lock sessionLock = new ReentrantLock();
    private static final Lock channelLock = new ReentrantLock();

    @Autowired
    public void setRemoteServerService(RemoteServerService remoteServerService) {
        JSchConnectUtil.remoteServerService = remoteServerService;
    }

    // 登陆Linux服务器
    public static Session getSession(RemoteServerRequest request) {
        String username = request.getUsername();
        String host = request.getHost();
        int port = request.getPort();
        String password = request.getNewPassword();

        Session session = null;
        sessionLock.lock();
        try {
            JSch jsch = new JSch();
            session = jsch.getSession(username, host, port);
            // 每次都会重新初始化session
            session.setPassword(password);
            // 配置Session参数
            Properties config = new Properties();
            // 不进行公钥的检查
            config.put("StrictHostKeyChecking", "no");
            session.setConfig(config);
            // 设置连接超时时间（s/秒）
            // session.setTimeout(300);
            session.connect();
            // 会话层保活
            session.setServerAliveInterval(30000);
            session.setServerAliveCountMax(2);
        } catch (Exception e) {
            throw new RuntimeException("连接Linux失败：" + e.getMessage());
        } finally {
            sessionLock.unlock();
        }
        return session;
    }

    public static Session getSession(RemoteServer remoteServer) {
        if (remoteServer == null) {
            return null;
        }
        String username = remoteServer.getUsername();
        String host = remoteServer.getHost();
        int port = remoteServer.getPort();
        String password = AesUtil.decrypt(remoteServer.getPasswordHash());

        Session session;
        sessionLock.lock();
        try {
            JSch jsch = new JSch();
            session = jsch.getSession(username, host, port);
            // 每次都会重新初始化session
            session.setPassword(password);
            // 配置Session参数
            Properties config = new Properties();
            // 不进行公钥的检查
            config.put("StrictHostKeyChecking", "no");
            session.setConfig(config);
            // 设置连接超时时间（s/秒）
            // session.setTimeout(300);
            session.connect();
            // 会话层保活
            session.setServerAliveInterval(30000);
            session.setServerAliveCountMax(2);
        } catch (Exception e) {
            throw new RuntimeException("连接Linux失败：" + e.getMessage());
        } finally {
            sessionLock.unlock();
        }
        return session;
    }

    public static Session getSession(BackupSource backupSource) {
        RemoteServer remoteServer = remoteServerService.getById(backupSource.getRemoteServerId());
        return getSession(remoteServer);
    }

    public static Session getSession(BackupTarget backupTarget) {
        RemoteServer remoteServer = remoteServerService.getById(backupTarget.getRemoteServerId());
        return getSession(remoteServer);
    }

    public static ChannelSftp getChannelSftp(Session session) {
        if (session == null) {
            return null;
        }
        ChannelSftp channelSftp;
        channelLock.lock();
        try {
            channelSftp = (ChannelSftp) session.openChannel("sftp");
            channelSftp.connect();
        } catch (Exception e) {
            throw new RuntimeException("获取SFTP通道失败：" + e.getMessage());
        } finally {
            channelLock.unlock();
        }
        return channelSftp;
    }

    public static ChannelSftp getChannelSftp(Long remoteServerId) {
        RemoteServer remoteServer = remoteServerService.getById(remoteServerId);
        Session session = getSession(remoteServer);
        return getChannelSftp(session);
    }

    public static ChannelSftp getChannelSftp(BackupSource backupSource) {
        Session session = getSession(backupSource);
        return getChannelSftp(session);
    }

    public static ChannelSftp getChannelSftp(BackupTarget backupTarget) {
        Session session = getSession(backupTarget);
        return getChannelSftp(session);
    }

    public static void downloadFile(ChannelSftp channelSftp, String remotePath, String localFilePath) {
        InputStream inputStream = null;
        FileOutputStream outputStream = null;
        channelLock.lock();
        try {
            channelSftp.chmod(511, remotePath);
            inputStream = channelSftp.get(remotePath, (SftpProgressMonitor) null);
            outputStream = new FileOutputStream(localFilePath);
            byte[] buffer = new byte[1024];
            int readCount;
            while ((readCount = inputStream.read(buffer)) > 0) {
                outputStream.write(buffer, 0, readCount);
            }
        } catch (SftpException | IOException e) {
            throw new ServiceException(remotePath + "download to:" + localFilePath + ", failed", e);
        } finally {
            channelLock.unlock();
            try {
                if (inputStream != null) {
                    inputStream.close();
                }
                if (outputStream != null) {
                    outputStream.close();
                }
            } catch (IOException e) {
                throw new RuntimeException("关闭连接失败（下载文件）：" + e.getMessage());
            }
        }
    }

    /**
     * 上传文件到SFTP服务器
     *
     * @param channel       已建立的SFTP会话
     * @param remotePath    远程文件路径
     * @param localFilePath 本地文件完整路径
     */
    public static void uploadFile(ChannelSftp channel, String remotePath, String localFilePath) {
        InputStream inputStream = null;
        channelLock.lock();
        try {
            // 处理远程路径
            if (StringUtils.isNotBlank(remotePath)) {
                // 去除最后的分隔符和文件名，只保留目录路径
                String remoteDir = remotePath.substring(0,
                        Math.max(remotePath.lastIndexOf('/'), remotePath.lastIndexOf('\\')));
                mkdirs(channel, remoteDir);
                channel.cd(remoteDir);
            }

            //上传文件
            inputStream = new FileInputStream(localFilePath);
            channel.put(inputStream, remotePath);
            channel.chmod(511, remotePath);

        } catch (SftpException e) {
            throw new ServiceException(localFilePath + "upload to:" + remotePath + ", failed", e);
        } catch (FileNotFoundException e) {
            throw new RuntimeException("本地文件未找到: " + localFilePath, e);
        } finally {
            channelLock.unlock();
            if (inputStream != null) {
                try {
                    inputStream.close();
                } catch (IOException e) {
                    throw new RuntimeException("关闭输入流失败: " + e.getMessage());
                }
            }
        }
    }

    public static void transfer(ChannelSftp srcChannel, ChannelSftp destChannel, String srcFilePath,
            String destFilePath) throws Exception {
        if (isSameServer(srcChannel, destChannel)) {
            // 同一服务器，直接复制
            transferOnSameServer(srcChannel, srcFilePath, destFilePath, true);
        } else {
            channelLock.lock();
            try (InputStream in = srcChannel.get(srcFilePath)) {
                // 直接流式传输，避免内存管道
                destChannel.put(in, destFilePath, ChannelSftp.OVERWRITE);
                destChannel.chmod(511, destFilePath);
            } catch (Exception e) {
                throw new ServiceException("srcInputStream获取失败",e);
            } finally {
                channelLock.unlock();
            }
        }

    }
    public static void transferOnSameServer(
            ChannelSftp channelSftp,  // 只需要一个 ChannelSftp
            String srcFilePath,
            String destFilePath,
            boolean overwrite
    ) throws Exception {
        channelLock.lock();
        try {
            ChannelExec channelExec = (ChannelExec) channelSftp.getSession().openChannel("exec");

            // 使用cp命令复制
            String command = overwrite
                    ? "cp -f " + srcFilePath + " " + destFilePath  // 强制覆盖
                    : "cp " + srcFilePath + " " + destFilePath;    // 不覆盖

            channelExec.setCommand(command);
            channelExec.connect();

            // 等待命令执行完成
            while (!channelExec.isClosed()) {
                Thread.sleep(100);
            }

            int exitStatus = channelExec.getExitStatus();
            channelExec.disconnect();

            if (exitStatus != 0) {
                throw new Exception("服务器端文件传输失败，退出码: " + exitStatus);
            }

            // 可选：修改目标文件权限
            channelSftp.chmod(511, destFilePath);
        } finally {
            channelLock.unlock();
        }
    }
    public static boolean isSameServer(ChannelSftp ch1, ChannelSftp ch2) throws Exception {
        if (ch1 == null || ch2 == null) {
            return false;
        }

        Session session1 = ch1.getSession();
        Session session2 = ch2.getSession();

        if (session1 == null || session2 == null) {
            return false;
        }

        // 比较主机、端口、用户名
        return session1.getHost().equals(session2.getHost())
                && session1.getPort() == session2.getPort()
                && session1.getUserName().equals(session2.getUserName());
    }

    public static boolean exists(String remotePath, ChannelSftp channelSftp) {
        channelLock.lock();
        try {
            channelSftp.lstat(remotePath);
            return true;
        } catch (SftpException e) {
            if (e.id == ChannelSftp.SSH_FX_NO_SUCH_FILE) {
                return false;
            }
            throw new ServiceException("SFTP操作失败", e);
        } catch (Exception e) {
            throw new ServiceException("SFTP通道打开失败", e);
        } finally {
            channelLock.unlock();
        }
    }

    /**
     * 检查远程路径是否是文件
     * 
     * @param remotePath 远程路径
     * @return true表示是文件夹，false表示不是文件夹或不存在
     */
    public static boolean isDir(String remotePath, ChannelSftp channelSftp) {
        channelLock.lock();
        try {
            SftpATTRS attrs = channelSftp.lstat(remotePath);
            return attrs.isDir();
        } catch (SftpException e) {
            if (e.id == ChannelSftp.SSH_FX_NO_SUCH_FILE) {
                throw new ServiceException("不存在此文件/文件夹", e);
            }
            return false;
        } catch (Exception e) {
            throw new ServiceException("SFTP通道打开失败", e);
        } finally {
            channelLock.unlock();
        }
    }

    /**
     * 创建远程目录（存在则不创建）
     */
    public static void mkdirs(ChannelSftp channel, String path) throws SftpException {
        channelLock.lock();
        try {
            String[] dirs = path.split("/");
            StringBuilder currentPath = new StringBuilder();

            for (String dir : dirs) {
                if (dir.isEmpty())
                    continue;

                currentPath.append("/").append(dir);

                try {
                    channel.cd(currentPath.toString());
                } catch (SftpException e) {
                    if (e.id == ChannelSftp.SSH_FX_NO_SUCH_FILE) {
                        channel.mkdir(currentPath.toString());
                    } else {
                        throw e;
                    }
                }
            }
        } finally {
            channelLock.unlock();
        }
    }

    /**
     * 递归删除目录文件
     */
    public static void safeDelete(String remotePath, ChannelSftp sftp, ClearStatistic clearStatistic)
            throws SftpException {
        channelLock.lock();
        try {
            SftpATTRS attrs = sftp.lstat(remotePath);

            if (attrs.isDir()) {
                // 递归删除目录内容
                Vector<ChannelSftp.LsEntry> files = sftp.ls(remotePath);
                for (ChannelSftp.LsEntry entry : files) {
                    if (!entry.getFilename().equals(".") && !entry.getFilename().equals("..")) {
                        String newPath = remotePath + "/" + entry.getFilename();
                        safeDelete(newPath, sftp, clearStatistic);
                    }
                }
                // 删除空目录
                sftp.rmdir(remotePath);
            } else {
                // 删除文件
                sftp.rm(remotePath);
            }
            clearStatistic.finishDeleteFileNum++;
        } catch (SftpException e) {
            if (e.id != ChannelSftp.SSH_FX_NO_SUCH_FILE) {
                throw new ServiceException("删除文件出现错误： ", e); // 忽略文件不存在的错误
            }
        } finally {
            channelLock.unlock();
        }
    }

    /**
     * 获取指定路径空余空间
     */
    public static long getUsableSpace(ChannelSftp channelSftp, String path)
            throws JSchException, InterruptedException {
        // 执行df命令获取磁盘信息
        String command = "df -k " + path; // -k 表示以KB为单位

        sessionLock.lock();
        try {
            ChannelExec channelExec = (ChannelExec) channelSftp.getSession().openChannel("exec");

            ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
            channelExec.setCommand(command);
            channelExec.setOutputStream(outputStream);
            channelExec.connect();

            // 等待命令执行完成
            while (!channelExec.isClosed()) {
                Thread.sleep(100);
            }
            channelExec.disconnect();

            // 解析输出结果
            String result = outputStream.toString();
            String[] lines = result.split("\n");
            if (lines.length >= 2) {
                String[] parts = lines[1].split("\\s+");
                if (parts.length >= 4) {
                    // 第四列为可用空间(KB)，转换为字节
                    return Long.parseLong(parts[3]) * 1024;
                }
            }
            throw new ServiceException("无法解析磁盘空间信息");
        } finally {
            sessionLock.unlock();
        }
    }

    public static long getFileSize(ChannelSftp channelSftp, String path) throws SftpException {
        channelLock.lock();
        try {
            SftpATTRS attrs = channelSftp.lstat(path);
            return attrs.getSize();
        } finally {
            channelLock.unlock();
        }
    }

    /**
     * 通过ChannelSftp对服务器端文件gzip压缩
     */
    public static void compressOnServer(ChannelSftp channelSftp, String remoteFilePath) throws Exception {
        sessionLock.lock();
        try {
            ChannelExec channelExec = (ChannelExec) channelSftp.getSession().openChannel("exec");
            channelExec.setCommand("gzip " + remoteFilePath);
            channelExec.connect();

            // 等待命令执行完成
            while (!channelExec.isClosed()) {
                Thread.sleep(100);
            }

            int exitStatus = channelExec.getExitStatus();
            channelExec.disconnect();

            if (exitStatus != 0) {
                throw new Exception("服务器端压缩失败，退出码: " + exitStatus);
            }
        } finally {
            sessionLock.unlock();
        }
    }

    /**
     * 通过ChannelSftp对服务器端gzip文件解压
     */
    public static void decompressOnServer(ChannelSftp channelSftp, String remoteGzipFilePath) throws ServiceException {
        sessionLock.lock();
        try {
            // 检查文件是否是.gz结尾
            if (!remoteGzipFilePath.endsWith(".gz")) {
                throw new ClientException("文件不是gzip格式: " + remoteGzipFilePath);
            }

            ChannelExec channelExec = (ChannelExec) channelSftp.getSession().openChannel("exec");
            // 使用gunzip命令解压，解压后会删除原.gz文件
            channelExec.setCommand("gunzip " + remoteGzipFilePath);
            channelExec.connect();

            // 等待命令执行完成
            while (!channelExec.isClosed()) {
                Thread.sleep(100);
            }

            int exitStatus = channelExec.getExitStatus();
            channelExec.disconnect();

            if (exitStatus != 0) {
                throw new ServiceException("服务器端解压失败，退出码: " + exitStatus);
            }
        } catch (JSchException e) {
            throw new ServiceException("服务器端解压失败 " + e.getMessage());
        } catch (InterruptedException e) {
            throw new ServiceException("服务器端解压失败 " + e.getMessage());
        } finally {
            sessionLock.unlock();
        }
    }

    public static String getFileMd5(ChannelSftp channelSftp, String remoteFilePath) throws Exception {
        if (!exists(remoteFilePath, channelSftp)) {
            throw new ServiceException("服务器不存在此文件: " + remoteFilePath);
        }

        sessionLock.lock();
        try {
            // 创建执行通道
            ChannelExec channelExec = (ChannelExec) channelSftp.getSession().openChannel("exec");

            // 构造计算MD5的命令（Linux/Unix系统）
            String command = "md5sum " + remoteFilePath + " | awk '{print $1}'";
            // 对于Mac OS X系统使用：md5 -q " + remoteFilePath

            ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
            channelExec.setCommand(command);
            channelExec.setOutputStream(outputStream);
            channelExec.connect();

            // 等待命令执行完成
            while (!channelExec.isClosed()) {
                Thread.sleep(100);
            }

            // 检查退出状态
            if (channelExec.getExitStatus() != 0) {
                throw new Exception("MD5计算失败，退出码: " + channelExec.getExitStatus());
            }

            channelExec.disconnect();

            // 返回MD5值（去掉可能的多余字符）
            return outputStream.toString().trim();
        } finally {
            sessionLock.unlock();
        }
    }

    public static boolean isFolderEmpty(ChannelSftp channelSftp, String dirPath) throws SftpException {
        channelLock.lock();
        try {
            // 列出目录内容（排除 "." 和 ".."）
            Vector<ChannelSftp.LsEntry> entries = channelSftp.ls(dirPath);
            for (ChannelSftp.LsEntry entry : entries) {
                String filename = entry.getFilename();
                if (!filename.equals(".") && !filename.equals("..")) {
                    return false; // 存在文件或子目录
                }
            }
            return true; // 空目录
        } catch (SftpException e) {
            if (e.id == ChannelSftp.SSH_FX_NO_SUCH_FILE) {
                throw e; // 目录不存在
            }
            throw e;
        } finally {
            channelLock.unlock();
        }
    }

    // 执行命令：可以多次执行，然后必须调用关闭接口
    public static String executeCommand(String command, Session session) {
        StringBuilder result = new StringBuilder();
        BufferedReader buf = null;
        ChannelExec channelExec = null;

        sessionLock.lock();
        try {
            channelExec = (ChannelExec) session.openChannel("exec");
            channelExec.setCommand(command);

            // 正确的流中没有数据就走错误流中去拿。
            InputStream in = channelExec.getInputStream();
            InputStream errStream = channelExec.getErrStream();
            channelExec.connect();

            buf = new BufferedReader(new InputStreamReader(in));
            String msg;
            while ((msg = buf.readLine()) != null) {
                result.append(msg);
            }

            if (StringUtils.isBlank(result.toString())) {
                buf = new BufferedReader(new InputStreamReader(errStream));
                String msgErr;
                while ((msgErr = buf.readLine()) != null) {
                    result.append(msgErr);
                }
            }
        } catch (Exception e) {
            throw new RuntimeException("关闭连接失败（执行命令）：" + e.getMessage());
        } finally {
            sessionLock.unlock();
            if (Objects.nonNull(buf)) {
                try {
                    buf.close();
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }
            if (channelExec != null) {
                channelExec.disconnect();
            }
        }
        return result.toString();
    }

    /**
     * 执行复杂shell命令
     *
     * @param cmds 多条命令
     * @return 执行结果
     * @throws Exception 连接异常
     */
    public static String execCmdByShell(List<String> cmds, Session session) {
        ChannelShell channelShell = null;
        String result = "";

        sessionLock.lock();
        try {
            channelShell = (ChannelShell) session.openChannel("shell");
            InputStream inputStream = channelShell.getInputStream();
            channelShell.setPty(true);
            channelShell.connect();
            OutputStream outputStream = channelShell.getOutputStream();
            PrintWriter printWriter = new PrintWriter(outputStream);
            for (String cmd : cmds) {
                printWriter.println(cmd);
            }
            printWriter.flush();
            byte[] tmp = new byte[1024];
            while (true) {
                while (inputStream.available() > 0) {
                    int i = inputStream.read(tmp, 0, 1024);
                    if (i < 0) {
                        break;
                    }
                    String s = new String(tmp, 0, i);
                    if (s.contains("--More--")) {
                        outputStream.write((" ").getBytes());
                        outputStream.flush();
                    }
                    System.out.println(s);
                }
                if (channelShell.isClosed()) {
                    System.out.println("exit-status:" + channelShell.getExitStatus());
                    break;
                }
                // 间隔1s后再执行
                try {
                    Thread.sleep(1000);
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }
            outputStream.close();
            inputStream.close();
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            sessionLock.unlock();
            if (channelShell != null) {
                channelShell.disconnect();
            }
        }

        return result;
    }

    /**
     * 关闭通道、关闭会话：释放资源
     * spring销毁前，关闭 所有会话 及 所有通道
     */
    public static void closeAll(Session session, ChannelSftp channelSftp) {
        if (Objects.nonNull(session) && session.isConnected()) {
            session.disconnect();
        }
        if (Objects.nonNull(channelSftp) && channelSftp.isConnected()) {
            channelSftp.disconnect();
        }
    }

    /**
     * 关闭ChannelSftp
     */
    public static void closeChannelSftp(ChannelSftp channelSftp) {
        if (Objects.nonNull(channelSftp) && channelSftp.isConnected()) {
            channelSftp.disconnect();
        }
    }
}