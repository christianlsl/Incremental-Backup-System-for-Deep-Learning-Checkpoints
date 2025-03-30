package org.chris;

import com.jcraft.jsch.JSchException;
import com.jcraft.jsch.Session;
import com.jcraft.jsch.SftpException;
import org.chris.common.utils.JSchConnectUtil;
import org.chris.entity.request.RemoteServerRequest;
import org.junit.Test;

import java.io.IOException;

//@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
//@RunWith(SpringRunner.class)
public class JSchUtilTest {

    @Test
    public void testDownload() {
        RemoteServerRequest request = new RemoteServerRequest();
        request.setPort(22);
        request.setHost("59.79.0.55");
        request.setUsername("christianlsl");
        request.setNewPassword("20011120lsl");
        Session session1 = JSchConnectUtil.getSession(request);
//        System.out.println(jSchUtil.ls("./"));
//        jSchUtil.downloadFile("/root/increment-backup.sql","F:/backup_test/increment-backup.sql",session1);
        JSchConnectUtil.closeSession(session1);
    }
//    @Test
//    public void testTransfer() throws JSchException, SftpException, IOException {
//        Session session1 = jSchUtil.getSession("root", "2001@Lsl", "47.96.125.121", 22);
//        Session session2 = jSchUtil.getSession("root", "2001@Lsl", "47.96.125.121", 22);
//        jSchUtil.transfer(session1,session2,"/root/increment-backup.sql","/home/increment-backup.sql");
//        jSchUtil.closeSession(session1);
//        jSchUtil.closeSession(session2);
//    }
}
