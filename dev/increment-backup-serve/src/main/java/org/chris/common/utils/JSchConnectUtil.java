package org.chris.common.utils;

import com.jcraft.jsch.*;
import lombok.Data;
import org.apache.commons.lang3.StringUtils;
import org.chris.entity.RemoteServer;
import org.chris.entity.request.RemoteServerRequest;
import org.springframework.stereotype.Component;

import javax.annotation.PreDestroy;
import java.io.*;
import java.util.*;
import java.util.stream.Collectors;

/**
 * <p>
 * JSch工具类
 * </p>
 * <li>交给spring管理：每个使用的地方都是单例，都是单独的这个类。（new 也可以）</li>
 * <li>所有方法都没有关闭（连接、会话），需要使用方自己关闭</li>
 */
@Component
public class JSchConnectUtil {

    // // 缓存session会话
    // private Session session;
    //
    // // 通道：执行命令
    // private ChannelExec channelExec;
    // // 通道：SFTP
    // private ChannelSftp channelSftp;
    // // 通道：执行复杂Shell命令
    // private ChannelShell channelShell;

    // 登陆Linux服务器
    public static Session getSession(RemoteServerRequest request) {
        String username = request.getUsername();
        String host = request.getHost();
        int port = request.getPort();
        String password = request.getNewPassword();

        Session session = null;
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
            session.setTimeout(300);
            session.connect();
        } catch (Exception e) {
            throw new RuntimeException("连接Linux失败：" + e.getMessage());
        }
        return session;
    }

    // 执行命令：可以多次执行，然后必须调用关闭接口
    public static String executeCommand(String command, Session session) {
        StringBuilder result = new StringBuilder();
        BufferedReader buf = null;
        ChannelExec channelExec = null;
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
            if (channelShell != null) {
                channelShell.disconnect();
            }
        }

        return result;
    }

    public static void downloadFile(String remotePath, String localFilePath, Session session) {
        InputStream inputStream = null;
        FileOutputStream outputStream = null;
        ChannelSftp channelSftp = null;
        try {
            // 调用jsch工具的sftp通道得到yaml文件的流
            channelSftp = (ChannelSftp) session.openChannel("sftp");
            channelSftp.connect();
            inputStream = channelSftp.get(remotePath, (SftpProgressMonitor) null);
            outputStream = new FileOutputStream(localFilePath);
            byte[] buffer = new byte[1024];
            int readCount;
            while ((readCount = inputStream.read(buffer)) > 0) {
                outputStream.write(buffer, 0, readCount);
            }
        } catch (JSchException | SftpException | IOException e) {
            throw new RuntimeException(e);
        } finally {
            if (channelSftp != null) {
                channelSftp.disconnect();
            }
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

    public static void uploadFile(Session session, String remotePath, String localFilePath, String fileName) {
        ChannelSftp channel = null;
        InputStream inputStream = null;
        try {
            channel = (ChannelSftp) session.openChannel("sftp");
            channel.connect();
            if (StringUtils.isNotBlank(remotePath)) {
                channel.cd(remotePath);
            }
            inputStream = new FileInputStream(localFilePath);
            channel.put(inputStream, fileName);
        } catch (JSchException | SftpException | FileNotFoundException e) {
            throw new RuntimeException(e);
        } finally {
            if (channel != null) {
                channel.disconnect();
            }
            if (inputStream != null) {
                try {
                    inputStream.close();
                } catch (IOException e) {
                    throw new RuntimeException("关闭文件流异常", e);
                }
            }
        }
    }

    public static void transfer(Session srcSession, Session destSession, String srcFilePath, String destFilePath)
            throws JSchException, SftpException, IOException {

        // 1. 建立到源服务器的连接
        ChannelSftp srcChannel = (ChannelSftp) srcSession.openChannel("sftp");
        srcChannel.connect();
        // 2. 建立到目标服务器的连接
        ChannelSftp destChannel = (ChannelSftp) destSession.openChannel("sftp");
        destChannel.connect();
        // 3. 创建内存中转管道
        try {
            PipedInputStream pipedIn = new PipedInputStream();
            PipedOutputStream pipedOut = new PipedOutputStream(pipedIn);
            // 4. 启动传输线程
            new Thread(() -> {
                try {
                    srcChannel.get(srcFilePath, pipedOut);
                    pipedOut.close(); // 传输完成关闭管道
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }).start();

            // 5. 接收文件到目标服务器
            destChannel.put(pipedIn, destFilePath, ChannelSftp.OVERWRITE);
            try {
                if (pipedIn != null)
                    pipedIn.close();
            } catch (IOException e) {
                throw new RuntimeException("关闭管道输入流失败: " + e.getMessage());
            }
        } catch (IOException e) {
            throw new RuntimeException("创建管道失败", e);
        } finally {
            srcChannel.disconnect();
            destChannel.disconnect();
        }
    }

    // ls命令：获取文件夹的信息
    public static List<String> ls(String path, Session session) {
        List<String> fileNames = new ArrayList<>();
        ChannelSftp channelSftp = null;
        try {
            channelSftp = (ChannelSftp) session.openChannel("sftp");
            channelSftp.connect();

            Vector<ChannelSftp.LsEntry> fileList = channelSftp.ls(path);
            fileList.forEach(System.out::println);
            fileNames = fileList.stream()
                    .map(ChannelSftp.LsEntry::getFilename)
                    .collect(Collectors.toList());

        } catch (Exception e) {
            throw new RuntimeException(e.getMessage());
        } finally {
            if (channelSftp != null) {
                channelSftp.disconnect();
            }
        }
        return fileNames;
    }

    // 读取服务器上的文件信息，转为File类型
    /**
     * 关闭通道、关闭会话：释放资源
     * spring销毁前，关闭 所有会话 及 所有通道
     */
    public static void closeSession(Session session) {
        if (Objects.nonNull(session) && session.isConnected()) {
            session.disconnect();
        }
    }

}