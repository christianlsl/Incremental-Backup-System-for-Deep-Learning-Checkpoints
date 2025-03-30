package org.chris.mapper;

import org.apache.ibatis.annotations.Param;
import org.chris.entity.BackupSource;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;

/**
* @description 针对表【backup_source】的数据库操作Mapper
*/
public interface BackupSourceMapper extends BaseMapper<BackupSource> {

    void updateBackupNum(@Param("sourceId") Long sourceId);

    String getRootPathById(@Param("sourceId") Long sourceId);

    boolean getIsRemoteById(@Param("sourceId") Long sourceId);
}




