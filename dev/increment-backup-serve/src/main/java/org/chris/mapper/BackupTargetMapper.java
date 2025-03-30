package org.chris.mapper;

import org.apache.ibatis.annotations.Param;
import org.chris.entity.BackupTarget;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;

/**
* @description 针对表【backup_target】的数据库操作Mapper
*/
public interface BackupTargetMapper extends BaseMapper<BackupTarget> {

    String getRootPathById(@Param("targetId") Long targetId);

    boolean getIsRemoteById(@Param("targetId") Long targetId);
}




