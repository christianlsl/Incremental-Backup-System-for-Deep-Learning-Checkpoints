package org.chris.mapper;

import org.apache.ibatis.annotations.Param;
import org.chris.entity.SysParam;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;

/**
* @description 针对表【sys_param】的数据库操作Mapper
*/
public interface SysParamMapper extends BaseMapper<SysParam> {

    void updateIgnoreParam(@Param("paramName") String paramName, @Param("valueStr") String valueStr);
}




