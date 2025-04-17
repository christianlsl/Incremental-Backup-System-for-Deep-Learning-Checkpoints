package org.chris.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.jcraft.jsch.ChannelSftp;
import com.jcraft.jsch.Session;
import org.chris.common.exception.ClientException;
import org.chris.common.page.PageResponse;
import org.chris.common.page.PageUtil;
import org.chris.common.utils.JSchConnectUtil;
import org.chris.entity.BackupSource;
import org.chris.entity.BackupTarget;
import org.chris.entity.RemoteServer;
import org.chris.entity.request.BackupTargetRequest;
import org.chris.service.BackupFileService;
import org.chris.service.BackupTargetService;
import org.chris.mapper.BackupTargetMapper;
import org.chris.service.RemoteServerService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

/**
 * @description 针对表【backup_target】的数据库操作Service实现
 */
@Service
public class BackupTargetServiceImpl extends ServiceImpl<BackupTargetMapper, BackupTarget>
        implements BackupTargetService {
    @Autowired
    private RemoteServerService remoteServerService;

    @Autowired
    private BackupFileService backupFileService;

    @Override
    public PageResponse<BackupTarget> pageBackupTarget(BackupTargetRequest pageRequest) {
        QueryWrapper<BackupTarget> queryWrapper = new QueryWrapper<>();
        if (pageRequest.getBackupSourceId() != null) {
            queryWrapper.eq("backup_source_id", pageRequest.getBackupSourceId());
        }

        if (!StringUtils.isEmpty(pageRequest.getTargetRootPath())) {
            queryWrapper.like("target_root_path", pageRequest.getTargetRootPath());
        }
        queryWrapper.orderBy(true, false, "create_time");
        IPage<BackupTarget> page = baseMapper.selectPage(PageUtil.convert(pageRequest), queryWrapper);
        return PageUtil.convert(page);
    }

    @Override
    public void updateTargetById(BackupTarget target) {
        checkTarget(target);
        baseMapper.updateById(target);
    }

    @Override
    public void saveTarget(BackupTarget target) {
        checkTarget(target);
        baseMapper.insert(target);
    }

    @Override
    public void checkTargetRelevant(BackupTarget newtarget) {
        Long targetId = newtarget.getId();
        BackupTarget oldTarget = baseMapper.selectById(targetId);
        if (oldTarget.getIsRemote()!=newtarget.getIsRemote()||oldTarget.getTargetRootPath()!=newtarget.getTargetRootPath()) {
            backupFileService.deleteBackupFileByTargetId(targetId);
        }
    }

    /**
     * 检查数据备份目标目录是否正确
     *
     * @param backuptarget
     * @return
     */
    // todo 待完善对目录的判断
    private void checkTarget(BackupTarget backuptarget) {
        if (backuptarget == null) {
            throw new ClientException("数据备份目标目录路径不能为空");
        }
        if (backuptarget.getIsRemote()) {
            RemoteServer remoteServer = remoteServerService.getById(backuptarget.getRemoteServerId());
            Session session = JSchConnectUtil.getSession(remoteServer);
            ChannelSftp channelSftp = JSchConnectUtil.getChannelSftp(session);
            try {
                JSchConnectUtil.mkdirs(channelSftp, backuptarget.getTargetRootPath());
            } catch (Exception e) {
                throw new ClientException("数据备份目标目录无法创建，请检查路径是否正确");
            }
            JSchConnectUtil.closeAll(session,channelSftp);
        }
    }
}
