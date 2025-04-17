package org.chris.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.jcraft.jsch.ChannelSftp;
import com.jcraft.jsch.Session;
import org.chris.common.exception.ClientException;
import org.chris.common.page.PageResponse;
import org.chris.common.page.PageUtil;
import org.chris.entity.BackupSource;
import org.chris.entity.RemoteServer;
import org.chris.entity.request.BackupSourceRequest;
import org.chris.common.utils.JSchConnectUtil;
import org.chris.service.BackupFileService;
import org.chris.service.BackupSourceService;
import org.chris.mapper.BackupSourceMapper;
import org.chris.service.RemoteServerService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.io.File;
import java.rmi.ServerException;

/**
 * @description 针对表【backup_source】的数据库操作Service实现
 */
@Service
public class BackupSourceServiceImpl extends ServiceImpl<BackupSourceMapper, BackupSource>
        implements BackupSourceService {
    @Autowired
    private RemoteServerService remoteServerService;

    @Autowired
    private BackupFileService backupFileService;

    @Override
    public PageResponse<BackupSource> pageBackupSource(BackupSourceRequest sourceRequest) {
        QueryWrapper<BackupSource> queryWrapper = new QueryWrapper<>();
        if (!StringUtils.isEmpty(sourceRequest.getRootPath())) {
            queryWrapper.like("root_path", sourceRequest.getRootPath());
        }
        if (!StringUtils.isEmpty(sourceRequest.getBackupName())) {
            queryWrapper.like("backup_name", sourceRequest.getBackupName());
        }
        if (sourceRequest.getBackupType() != null) {
            queryWrapper.like("backup_type", sourceRequest.getBackupType());
        }
        queryWrapper.orderBy(true, false, "create_time");
        IPage<BackupSource> page = baseMapper.selectPage(new Page(sourceRequest.getCurrent(), sourceRequest.getSize()),
                queryWrapper);

        return PageUtil.convert(page);
    }

    @Override
    public void saveSource(BackupSource backupSource) {
        checkSource(backupSource);
        baseMapper.insert(backupSource);
    }

    @Override
    public void updateSourceById(BackupSource backupSource) {
        checkSource(backupSource);
        baseMapper.updateById(backupSource);
    }

    @Override
    public void updateBackupNum(Long sourceId) {
        baseMapper.updateBackupNum(sourceId);
    }

    @Override
    public void checkSourceRelevant(BackupSource newSource) {
        Long sourceId = newSource.getId();
        BackupSource oldSource = baseMapper.selectById(sourceId);
        if (oldSource.getIsRemote()!=newSource.getIsRemote()||oldSource.getIsCompress()!=newSource.getIsCompress()||oldSource.getRootPath()!=newSource.getRootPath()) {
            backupFileService.deleteBackupFileBySourceId(sourceId);
        }
    }

    /**
     * 检查数据源是否正确
     *
     * @param backupSource
     * @return
     */
    private void checkSource(BackupSource backupSource){
        if (backupSource == null) {
            throw new ClientException("数据源根路径不能为空");
        }
        if (backupSource.getIsRemote()) {
            RemoteServer remoteServer = remoteServerService.getById(backupSource.getRemoteServerId());
            Session session = JSchConnectUtil.getSession(remoteServer);
            ChannelSftp channelSftp =  JSchConnectUtil.getChannelSftp(session);
            if(!JSchConnectUtil.isDir(backupSource.getRootPath(),channelSftp)) {
                throw new ClientException("数据源根路径不是一个目录，而是一个文件，请检查路径是否正确");
            }
            JSchConnectUtil.closeAll(session,channelSftp);
        }else{
            File file = new File(backupSource.getRootPath());
            if (!file.exists()) {
                throw new ClientException("数据源根路径没有对应的目录，请检查路径是否正确");
            }
            if (!file.isDirectory()) {
                throw new ClientException("数据源根路径不是一个目录，而是一个文件，请检查路径是否正确");
            }
        }
    }
}
