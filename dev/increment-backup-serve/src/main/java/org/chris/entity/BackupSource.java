package org.chris.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;

import java.io.Serializable;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.jcraft.jsch.ChannelSftp;
import com.jcraft.jsch.Session;
import lombok.Data;
import lombok.experimental.Accessors;
import org.chris.entity.base.BaseEntity;

/**
 * @TableName backup_source
 */
@TableName(value = "backup_source")
@Data
@Accessors(chain = true)
public class BackupSource extends BaseEntity implements Serializable {
    /**
     * 根目录
     */
    private String rootPath;
    /**
     * false:不在服务器 true：在服务器
     */
    private Boolean isRemote;

    private Long remoteServerId;

    @TableField(exist = false)
    @JsonIgnore
    private Session sourceSession;

    @TableField(exist = false)
    @JsonIgnore
    private ChannelSftp sourceChannelSftp;

    /**
     * 备份名称，可以总结一下是备份什么的
     */
    private String backupName;

    /**
     * 备份类型 0：数据源的数据全部备份到多个目标目录中 1：数据源的数据分散备份到多个目标目录中
     */
    private Integer backupType;

    /**
     * 备份次数
     */
    private Integer backupNum = 0;

    /**
     * 是否压缩 0：不压缩 1：压缩
     */
    private Integer isCompress;

    @TableField(exist = false)
    private static final long serialVersionUID = 1L;

}