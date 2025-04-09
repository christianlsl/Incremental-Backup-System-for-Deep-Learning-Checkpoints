package org.chris.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.Accessors;
import org.chris.entity.base.BaseEntity;

import java.io.Serializable;

/**
 * @TableName remote_server
 */
@TableName(value = "remote_server")
@Data
@Accessors(chain = true)
@AllArgsConstructor
@NoArgsConstructor
public class RemoteServer extends BaseEntity implements Serializable {
    /**
     * 服务器地址(IP/域名)
     */
    private String host;

    /**
     * SSH端口号 (取值范围: 1-65535，默认值: 22)
     */
    private Integer port = 22;

    /**
     * 登录用户名
     */
    private String username;

    /**
     * bcrypt加密后的密码
     */
    @TableField("password_hash")
    private String passwordHash;

    /**
     * 唯一连接名称 (用于标识连接)
     */
    private String connectionName;

}
