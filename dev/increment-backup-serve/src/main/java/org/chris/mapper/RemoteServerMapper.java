package org.chris.mapper;

import org.apache.ibatis.annotations.Param;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.chris.entity.RemoteServer;

public interface RemoteServerMapper extends BaseMapper<RemoteServer> {
    Long selectIDByOffset(@Param("offset") long offset);

    String selectNameByID(@Param("id") long id);
}
