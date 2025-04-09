package org.chris.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import java.io.Serializable;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import com.jcraft.jsch.ChannelSftp;
import com.jcraft.jsch.Session;
import lombok.Data;
import org.chris.entity.base.BaseEntity;

/**
 * 
 * @TableName backup_target
 */
@TableName(value ="backup_target")
@Data
public class BackupTarget extends BaseEntity implements Serializable {
    /**
     * 数据源ID
     */
    @JsonSerialize(using = ToStringSerializer.class)
    private Long backupSourceId;
    /**
     * false:不在服务器 true：在服务器
     */
    private Boolean isRemote;

    private Long remoteServerId;

    @TableField(exist = false)
    @JsonIgnore
    private Session targetSession;

    @TableField(exist = false)
    @JsonIgnore
    private ChannelSftp targetChannelSftp;
    /**
     * 目标备份目录
     */
    private String targetRootPath;

    @TableField(exist = false)
    private static final long serialVersionUID = 1L;
}