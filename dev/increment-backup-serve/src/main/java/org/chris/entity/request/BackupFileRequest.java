package org.chris.entity.request;

import lombok.Data;
import org.chris.common.page.PageRequest;

import java.io.Serializable;
import java.util.Date;

@Data
public class BackupFileRequest extends PageRequest implements Serializable {
    /**
     * 文件名
     */
    private String fileName;
    /**
     * 属于哪个数据源
     */
    private Long backupSourceId;

    /**
     * 属于哪个备份目录
     */
    private Long backupTargetId;

    /**
     * 源文件的路径
     */
    private String sourceFilePath;

    /**
     * 目标目录文件的路径
     */
    private String targetFilePath;

    /**
     * 备份数量
     */
    private Integer backupNum;

    /**
     * 最后一次备份时间
     */
    private Date lastBackupTime;

}
