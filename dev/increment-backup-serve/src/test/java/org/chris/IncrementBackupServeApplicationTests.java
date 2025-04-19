//package org.chris;
//
//import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
//import org.chris.entity.BackupFile;
//import org.chris.entity.BackupTask;
//import org.chris.mapper.BackupFileMapper;
//import org.chris.service.BackupTaskService;
//import org.junit.jupiter.api.Test;
//import org.junit.runner.RunWith;
//import org.springframework.beans.factory.annotation.Autowired;
//import org.springframework.boot.test.context.SpringBootTest;
//import org.springframework.test.context.ContextConfiguration;
//import org.springframework.test.context.junit4.SpringRunner;
//
//import java.util.List;
//
////@SpringBootTest
//@RunWith(SpringRunner.class)
//@ContextConfiguration(classes = {IncrementBackupServeApplication.class})
//@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
//class IncrementBackupServeApplicationTests {
//
////    @Autowired
////    private BackupTaskService backupTaskService;
////    @Autowired
////    private BackupFileMapper backupFileMapper;
////
////    @Test
////    void testGetSource() {
////        BackupSource source = backupSourceService.getById("7392442370742026240");
////        System.out.println(source.getRemoteServerId());
////    }
//
//
////    @Test
////    void dasd(){
////        BackupTask backupTask = new BackupTask("dasdas", "dsadas",
////                10, 0, 10L, 0L, 0,"0.0");
////        backupTaskService.save(backupTask);
////    }
//
//    @Test
//    void dashidas() {
//        QueryWrapper<BackupTask> backupTaskQueryWrapper = new QueryWrapper<>();
//        backupTaskQueryWrapper.ne("backup_status", 2);
//        List<BackupTask> taskList = backupTaskService.list(backupTaskQueryWrapper);
//    }
//
//    @Test
//    void testSpeed() {
//        long start = System.currentTimeMillis();
////        Long aLong = backupFileMapper.selectCount(new QueryWrapper<>());
////        QueryWrapper<BackupFile> fileQueryWrapper = new QueryWrapper<>();
////        fileQueryWrapper.orderByDesc("id");
////        fileQueryWrapper.last("LIMIT 10");
////        backupFileMapper.selectList(fileQueryWrapper);
//
////        Long maxId = backupFileMapper.getMaxId();
////        System.out.println("maxId：" + maxId);
//        Long id = backupFileMapper.selectID();
//        Long id = backupFileMapper.selectID();
//        System.out.println("id：" + id);
//        System.out.println("查id时间：" + (System.currentTimeMillis() - start) + "ms");
//        start = System.currentTimeMillis();
//        System.out.println("输出fileList");
//        List<BackupFile> fileList = backupFileMapper.selectListByBiggerID(id);
//        System.out.println("查数据时间：" + (System.currentTimeMillis() - start) + "ms");
////        System.out.println("输出fileList1");
////        List<BackupFile> fileList1 =backupFileMapper.selectListTest();
//
////        System.out.println("输出fileList");
//////        System.out.println(fileList.toString());
////        for (BackupFile backupFile : fileList) {
////            System.out.println(backupFile.toString());
////        }
////
////        System.out.println("输出fileList1");
//////        System.out.println(fileList1.toString());
////        for (BackupFile backupFile : fileList1) {
////            System.out.println(backupFile.toString());
////        }
//
//
//    }
//}
