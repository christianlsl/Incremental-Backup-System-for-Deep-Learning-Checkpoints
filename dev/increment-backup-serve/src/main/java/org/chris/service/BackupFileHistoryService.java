package org.chris.service;

import org.chris.common.page.PageResponse;
import org.chris.entity.BackupFileHistory;
import com.baomidou.mybatisplus.extension.service.IService;
import org.chris.entity.request.BackupFileHistoryRequest;

import java.util.List;

/**
 * @description 针对表【backup_file_history】的数据库操作Service
 */
public interface BackupFileHistoryService extends IService<BackupFileHistory> {

    BackupFileHistory getLastBackupHistory(long fileId);

    PageResponse<BackupFileHistory> pageBackupFileHistory(BackupFileHistoryRequest request);

    void removeByFileIds(List<Long> removeBackupFileIdList);

    List<BackupFileHistory> listFileHistoryListByFileIds(List<Long> removeBackupFileIdList);

    List<BackupFileHistory> listLastBackupHistoryByBackupFileIdList(List<Long> exitBackupFileIdList);

    void updateBatch(List<BackupFileHistory> buffer);
}
