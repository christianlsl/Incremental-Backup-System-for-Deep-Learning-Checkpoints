package org.chris.entity;

import lombok.AllArgsConstructor;
import lombok.Data;

import java.util.List;

@Data
@AllArgsConstructor
public class Task {
    private BackupSource source;
    private BackupTarget target;
    private List<BackupTarget> targetList;
}
