package org.chris.entity;

import lombok.AllArgsConstructor;
import lombok.Data;


@Data
@AllArgsConstructor
public class BackupStatistic {
    /**
     * 已完成备份的文件数量
     */
    public int finishBackupFileNum;
    /**
     * 已完成备份的字节数量
     */
    public long finishBackupByteNum;
    /**
     * 备份的文件数量
     */
    public int totalBackupFileNum;
    /**
     * 备份的字节数
     */
    public long totalBackupByteNum;
    /**
     * 记录秒数
     */
    public long second;

}
