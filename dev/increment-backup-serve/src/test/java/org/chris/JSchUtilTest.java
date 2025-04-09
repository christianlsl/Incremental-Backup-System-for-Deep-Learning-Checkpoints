package org.chris;

import com.jcraft.jsch.ChannelSftp;
import com.jcraft.jsch.JSchException;
import com.jcraft.jsch.Session;
import com.jcraft.jsch.SftpException;
import org.chris.common.utils.JSchConnectUtil;
import org.chris.entity.RemoteServer;
import org.chris.entity.request.RemoteServerRequest;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import java.io.IOException;
import java.util.List;
import java.util.Vector;

//@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
//@RunWith(SpringRunner.class)
public class JSchUtilTest {

    private Session session;

    private ChannelSftp channelSftp;

    @Before
    @Test
    public void setUp() throws Exception {
        RemoteServerRequest request = new RemoteServerRequest();
        request.setNewPassword("2001@Lsl");
        request.setHost("47.96.125.121");
        request.setPort(22);
        request.setUsername("root");
        session = JSchConnectUtil.getSession(request);
        channelSftp = JSchConnectUtil.getChannelSftp(session);
    }

    @Test
    public void testFileSize() throws SftpException{
        long size = JSchConnectUtil.getFileSize(channelSftp, "/home/admin/CaptainOCR/crnn");
        System.out.println(size);
    }

    @Test
    public void testList() throws SftpException{
        Vector<ChannelSftp.LsEntry> fileList = channelSftp.ls("/home/admin/CaptainOCR");
        System.out.println(fileList);
    }

    @Test
    public void testDownload() throws JSchException, SftpException, IOException {
        JSchConnectUtil.downloadFile(channelSftp,"/home/admin/CaptainOCR/output/2024-07-14-05-44/checkpoints/checkpoint_198_acc_0.7179.pth", "F:/backup_test/remote_backupOCR/output/2024-07-14-05-44/checkpoints/checkpoint_198_acc_0.7179.pth");
    }
    @Test
    public void testUpload() throws JSchException, SftpException, IOException {
        JSchConnectUtil.uploadFile(channelSftp, "/home/admin/CaptainOCR/requirements.txt", "F:/backup_test/requirements.txt",
                "increment-backup.sql");
    }

    @Test
    public void testTransfer() throws JSchException, SftpException, IOException {
        JSchConnectUtil.transfer(channelSftp, channelSftp, "/home/admin/CaptainOCR/requirements.txt", "/home/admin/test_target/requirements.txt");
    }

    @Test
    public void testExists(){
        boolean exists = JSchConnectUtil.exists("/home/admin/CaptainOCR/requirements.txt", channelSftp);
        System.out.println(exists);
    }

    @Test
    public void testIsDir(){
        boolean isDir = JSchConnectUtil.isDir("/home/admin/CaptainOCR", channelSftp);
        System.out.println(isDir);
    }
    @Test
    public void testGetUsableSpace() throws JSchException,InterruptedException {
        Long space = JSchConnectUtil.getUsableSpace(channelSftp,"/home/admin/backupOCR");
        System.out.println(space);
    }

    @Test
    public void testCompress() throws Exception {
        JSchConnectUtil.compressOnServer(channelSftp, "/home/admin/backupOCR/requirements.txt");
    }
    @Test
    public void testMd5() throws Exception {
        String MD5 = JSchConnectUtil.getFileMd5(channelSftp, "/home/admin/backupOCR/requirements.txt.gz");
        System.out.println(MD5);
    }

    @Test
    @After
    public void tearDown() throws Exception {
        JSchConnectUtil.closeAll(session,channelSftp);

    }
}
