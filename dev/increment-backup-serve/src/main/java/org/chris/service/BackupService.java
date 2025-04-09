package org.chris.service;

import org.chris.entity.Task;

import java.io.IOException;
import java.rmi.ServerException;
import java.util.List;


public interface BackupService {
    void backupBySourceId(Long sourceId, List<Task> taskList) throws IOException;

    List<Task> checkSourceAndTarget(Long sourceId) throws ServerException;
}
