package org.chris.entity;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class ClearStatistic {
    /**
     * 已完成删除的文件数量
     */
    public int finishDeleteFileNum;
}
