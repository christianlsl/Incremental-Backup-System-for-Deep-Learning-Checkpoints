package org.chris.service;

import org.chris.common.page.PageResponse;
import org.chris.entity.BackupTask;
import com.baomidou.mybatisplus.extension.service.IService;
import org.chris.entity.request.BackupTaskRequest;

import java.util.List;

/**
* @description 针对表【backup_task】的数据库操作Service
*/
public interface BackupTaskService extends IService<BackupTask> {

    List<BackupTask> listProcessingTask();

    void updateNotFinishedTask();

    PageResponse<BackupTask> pageBackupTask(BackupTaskRequest request);
}
