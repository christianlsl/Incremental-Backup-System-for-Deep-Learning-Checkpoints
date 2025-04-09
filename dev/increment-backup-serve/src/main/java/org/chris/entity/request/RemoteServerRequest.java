package org.chris.entity.request;

import com.baomidou.mybatisplus.annotation.TableField;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.chris.common.page.PageRequest;

import java.io.Serializable;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class RemoteServerRequest extends PageRequest implements Serializable {
    private Long id;
    private String host;
    private Integer port;
    private String username;
    private String connectionName;
    private String newPassword;
    private String oldPassword;

}
