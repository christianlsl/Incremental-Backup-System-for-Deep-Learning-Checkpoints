package org.chris.service;

import org.chris.entity.SysParam;
import com.baomidou.mybatisplus.extension.service.IService;
import org.chris.entity.sysParam.IgnoreParam;

import java.util.List;

/**
* @description 针对表【sys_param】的数据库操作Service
*/
public interface SysParamService extends IService<SysParam> {

    void updateIgnore(IgnoreParam ignoreParam);

    List<String> getIgnoreFileOrIgnoreDir(String paramName);
}
