package org.chris.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.util.Date;

/**
 * @TableName clear_task
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class ClearTask implements Serializable {

    /**
     * 使用雪花算法来生成ID
     */
    @JsonSerialize(using = ToStringSerializer.class)
    private Long id;

    /**
     * 清理数据源根目录
     */
    private String clearSourceRoot;

    /**
     * 清理目标根目录
     */
    // private String clearTargetRoot;

    /**
     * 该次清理的总文件数量
     */
    private Long totalFileNum;

    /**
     * 已经完成清理的总文件数量（并非完全最准确，一秒钟统计一次，如果服务被切断，这个数据就不再可信）
     */
    private Long finishFileNum;

    /**
     * 状态 0：刚创建 1：正在执行清理 2：清理完成 3：清理失败 4：暂停
     */
    private Integer clearStatus;

    /**
     * 文件数量 清理进度百分比
     */
    @TableField(exist = false)
    private String clearNumProgress;

    /**
     * 清理开始时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date startTime;

    /**
     * 清理花费时间
     */
    private Long clearTime;

    /**
     * 所删除的文件数量
     */
    private int finishDeleteFileNum;

    @TableField(exist = false)
    private static final long serialVersionUID = 1L;
}