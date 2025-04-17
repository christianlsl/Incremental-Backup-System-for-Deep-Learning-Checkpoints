package org.chris.service;

import org.chris.common.page.PageResponse;
import org.chris.entity.BackupTarget;
import com.baomidou.mybatisplus.extension.service.IService;
import org.chris.entity.request.BackupTargetRequest;

/**
* @description 针对表【backup_target】的数据库操作Service
*/
public interface BackupTargetService extends IService<BackupTarget> {

    PageResponse<BackupTarget> pageBackupTarget(BackupTargetRequest pageRequest);

    void updateTargetById(BackupTarget target);

    void saveTarget(BackupTarget target);

    void checkTargetRelevant(BackupTarget target);
}
