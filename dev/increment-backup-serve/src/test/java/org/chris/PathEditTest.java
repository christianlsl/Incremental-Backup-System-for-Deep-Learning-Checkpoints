package org.chris;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import org.chris.common.page.PageResponse;
import org.chris.entity.*;
import org.chris.entity.request.BackupFileHistoryRequest;
import org.chris.entity.request.BackupFileRequest;
import org.chris.service.*;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.junit4.SpringRunner;

import java.util.List;

@RunWith(SpringRunner.class)
@ContextConfiguration(classes = {IncrementBackupServeApplication.class})
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
public class PathEditTest {
    @Autowired
    private BackupSourceService backupSourceService;
    @Autowired
    private BackupTargetService backupTargetService;
    @Autowired
    private BackupFileService backupFileService;
    @Autowired
    private BackupTaskService backupTaskService;
    @Autowired
    private BackupFileHistoryService backupFileHistoryService;


    @Test
    public void backupSourcePathEdit() {
        List<BackupSource> list = backupSourceService.list();
        for (BackupSource backupSource : list) {
            if (backupSource.getRootPath().startsWith("/Volumes/MacSpan")) {
                backupSource.setRootPath("E:" + backupSource.getRootPath().replace("/Volumes/MacSpan", ""));
            } else if (backupSource.getRootPath().startsWith("/Volumes/Win")) {
                backupSource.setRootPath("D:" + backupSource.getRootPath().replace("/Volumes/Win", ""));
            }
        }
        backupSourceService.updateBatchById(list);
    }

    @Test
    public void backupTargetPathEdit() {
        List<BackupTarget> list = backupTargetService.list();
        for (BackupTarget item : list) {
            if (item.getTargetRootPath().startsWith("/Volumes/Dam")) {
                item.setTargetRootPath("Z:" + item.getTargetRootPath().replace("/Volumes/Dam", ""));
            }
        }
        backupTargetService.updateBatchById(list);
    }

//    @Test
//    public void backupTaskPathEdit() {
//        List<BackupTask> list = backupTaskService.list();
//        for (BackupTask item : list) {
//            if (item.getBackupSourceRoot().startsWith("/Volumes/MacSpan")) {
//                item.setBackupSourceRoot("E:" + item.getBackupSourceRoot().replace("/Volumes/MacSpan", ""));
//            } else if (item.getBackupSourceRoot().startsWith("/Volumes/Win")) {
//                item.setBackupSourceRoot("D:" + item.getBackupSourceRoot().replace("/Volumes/Win", ""));
//            }
//            if (item.getBackupTargetRoot().startsWith("/Volumes/Dam")) {
//                item.setBackupTargetRoot("Z:" + item.getBackupTargetRoot().replace("/Volumes/Dam", ""));
//            }
//        }
//        backupTaskService.updateBatchById(list);
//    }

    @Test
    public void backupFilePathEdit() {
//        List<BackupFile> list = backupFileService.list();
//        for (BackupFile item : list) {
//            if (item.getSourceFilePath().startsWith("/Volumes/MacSpan")) {
//                item.setSourceFilePath("E:" + item.getSourceFilePath().replace("/Volumes/MacSpan", ""));
//            } else if (item.getSourceFilePath().startsWith("/Volumes/Win")) {
//                item.setSourceFilePath("D:" + item.getSourceFilePath().replace("/Volumes/Win", ""));
//            }
//        }
//        backupFileService.updateBatchByIdAndSourceId(list);

        BackupFileRequest backupFileRequest = new BackupFileRequest();
        backupFileRequest.setSize(2000L);
        long current = 0L;
        long totalFileNum = -1;
        while (true) {
            //// 查询数据，监测看哪些文件需要被删除
            // 分页查询出数据，即分批检查，避免数据量太大，占用太多内存
            backupFileRequest.setCurrent(current);
            PageResponse<BackupFile> backupFilePageResponse = backupFileService.pageBackupFileV1(backupFileRequest, false);
            if (totalFileNum == -1 && backupFilePageResponse.getTotal() != null) {
                totalFileNum = backupFilePageResponse.getTotal();
            }
            if (!backupFilePageResponse.getRecords().isEmpty()) {
                for (BackupFile item : backupFilePageResponse.getRecords()) {
                    if (item.getSourceFilePath().startsWith("/Volumes/MacSpan")) {
                        item.setSourceFilePath("E:" + item.getSourceFilePath().replace("/Volumes/MacSpan", ""));
                    } else if (item.getSourceFilePath().startsWith("/Volumes/Win")) {
                        item.setSourceFilePath("D:" + item.getSourceFilePath().replace("/Volumes/Win", ""));
                    }
                    if (item.getTargetFilePath().startsWith("/Volumes/Dam")) {
                        item.setTargetFilePath("Z:" + item.getTargetFilePath().replace("/Volumes/Dam", ""));
                    }
                    backupFileService.update(item, new QueryWrapper<BackupFile>().eq("id", item.getId()).eq("backup_source_id", item.getBackupSourceId()));
                }
                // 换一页来检查
                current += 1;
            } else {
                // 查不出数据了，说明检查完了
                break;
            }

        }
    }

    @Test
    public void backupFileHistoryPathEdit() {

        BackupFileHistoryRequest backupFileRequest = new BackupFileHistoryRequest();
        backupFileRequest.setSize(2000L);
        long current = 0L;
        long totalFileNum = -1;
        while (true) {
            //// 查询数据，监测看哪些文件需要被删除
            // 分页查询出数据，即分批检查，避免数据量太大，占用太多内存
            backupFileRequest.setCurrent(current);
            PageResponse<BackupFileHistory> backupFilePageResponse = backupFileHistoryService.pageBackupFileHistory(backupFileRequest);
            if (totalFileNum == -1 && backupFilePageResponse.getTotal() != null) {
                totalFileNum = backupFilePageResponse.getTotal();
            }
            if (backupFilePageResponse.getRecords().size() > 0) {
                for (BackupFileHistory item : backupFilePageResponse.getRecords()) {
                    if (item.getBackupSourceFilePath() != null && item.getBackupSourceFilePath().startsWith("/Volumes/MacSpan")) {
                        item.setBackupSourceFilePath("E:" + item.getBackupSourceFilePath().replace("/Volumes/MacSpan", ""));
                    } else if (item.getBackupSourceFilePath() != null && item.getBackupSourceFilePath().startsWith("/Volumes/Win")) {
                        item.setBackupSourceFilePath("D:" + item.getBackupSourceFilePath().replace("/Volumes/Win", ""));
                    }
                    if (item.getBackupSourceFilePath() != null && item.getBackupTargetFilePath().startsWith("/Volumes/Dam")) {
                        item.setBackupTargetFilePath("Z:" + item.getBackupTargetFilePath().replace("/Volumes/Dam", ""));
                    }
                    backupFileHistoryService.update(item, new QueryWrapper<BackupFileHistory>().eq("id", item.getId()).eq("backup_source_id", item.getBackupSourceId()));
                }
                // 换一页来检查
                current += 1;
            } else {
                // 查不出数据了，说明检查完了
                break;
            }

        }
    }
}
