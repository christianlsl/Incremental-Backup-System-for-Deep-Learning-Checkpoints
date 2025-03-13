package org.chris.mapper;

import org.chris.entity.BackupTask;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;

/**
* @description 针对表【backup_task】的数据库操作Mapper
*/
public interface BackupTaskMapper extends BaseMapper<BackupTask> {

    void updateNotFinishedTask();

}




