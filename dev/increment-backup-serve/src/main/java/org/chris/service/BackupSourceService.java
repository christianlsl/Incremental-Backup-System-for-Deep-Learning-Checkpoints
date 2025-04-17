package org.chris.service;

import org.chris.common.page.PageResponse;
import org.chris.entity.BackupSource;
import com.baomidou.mybatisplus.extension.service.IService;
import org.chris.entity.request.BackupSourceRequest;

/**
* @description 针对表【backup_source】的数据库操作Service
*/
public interface BackupSourceService extends IService<BackupSource> {

    PageResponse<BackupSource> pageBackupSource(BackupSourceRequest sourceRequest);

    void saveSource(BackupSource backupSource);

    void updateSourceById(BackupSource source);

    void updateBackupNum(Long sourceId);

    void checkSourceRelevant(BackupSource source);
}
