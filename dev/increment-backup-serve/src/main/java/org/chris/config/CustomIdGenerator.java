package org.chris.config;

import com.baomidou.mybatisplus.core.incrementer.IdentifierGenerator;
import org.chris.common.utils.SnowFlakeUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;


@Component
public class CustomIdGenerator implements IdentifierGenerator {

    @Autowired
    private SnowFlakeUtil snowFlakeUtil;

    @Override
    public Number nextId(Object entity) {
        return snowFlakeUtil.nextId();
    }

}
