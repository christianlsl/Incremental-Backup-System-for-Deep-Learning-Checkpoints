package org.chris.entity.request;

import com.baomidou.mybatisplus.annotation.TableField;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import lombok.Data;
import org.chris.common.page.PageRequest;

import java.io.Serializable;

@Data
public class BackupTargetRequest extends PageRequest implements Serializable {

    /**
     * 数据源ID
     */
    @JsonSerialize(using = ToStringSerializer.class)
    private Long backupSourceId;

    /**
     * 目标备份目录
     */
    private String targetRootPath;

    @TableField(exist = false)
    private static final long serialVersionUID = 1L;
}
