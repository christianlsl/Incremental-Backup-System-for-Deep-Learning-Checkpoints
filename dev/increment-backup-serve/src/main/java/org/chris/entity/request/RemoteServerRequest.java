package org.chris.entity.request;

import com.baomidou.mybatisplus.annotation.TableField;
import lombok.Data;
import org.chris.common.page.PageRequest;

import java.io.Serializable;

@Data
public class RemoteServerRequest extends PageRequest implements Serializable {
    private Long id;
    private String host;
    private Integer port;
    private String username;
    private String connectionName;
    private String newPassword;
    private String oldPassword;

}
