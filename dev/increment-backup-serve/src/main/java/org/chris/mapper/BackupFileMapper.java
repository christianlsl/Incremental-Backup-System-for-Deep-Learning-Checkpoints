package org.chris.mapper;

import org.apache.ibatis.annotations.Param;
import org.chris.entity.BackupFile;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.chris.entity.request.BackupFileRequest;

import java.util.List;


public interface BackupFileMapper extends BaseMapper<BackupFile> {

    void updateBackupNum(@Param("fileId") long fileId);

    List<Long> selectSonFileIdListByFatherId(@Param("fatherId") Long fatherId);

    List<BackupFile> page(@Param("request") BackupFileRequest request);

    List<BackupFile> pageBackupFile(@Param("request") BackupFileRequest request);

    void deleteBackupFileBySourceId(@Param("backupSourceId") long backupSourceId);

    void deleteBackupFileByTargetId(@Param("backupTargetId") long backupTargetId);

    Long selectID();

    List<BackupFile> selectListByBiggerID(@Param("id") Long id);

    Long getMaxId();

    List<BackupFile> selectListTest();

    Long selectIDByOffset(@Param("offset") long offset);

    List<BackupFile> selectListBySourceId(@Param("backupSourceId") long backupSourceId);
}




