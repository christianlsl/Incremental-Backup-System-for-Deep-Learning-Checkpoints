package org.chris.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.jcraft.jsch.Session;
import org.chris.common.exception.ClientException;
import org.chris.common.page.PageResponse;
import org.chris.common.page.PageUtil;
import org.chris.common.utils.AesUtil;
import org.chris.common.utils.JSchConnectUtil;
import org.chris.entity.BackupSource;
import org.chris.entity.RemoteServer;
import org.chris.entity.request.RemoteServerRequest;
import org.chris.mapper.RemoteServerMapper;
import org.chris.service.RemoteServerService;
import org.mindrot.jbcrypt.BCrypt;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.List;
import java.util.Objects;

@Service
public class RemoteServerServiceImpl extends ServiceImpl<RemoteServerMapper, RemoteServer>
        implements RemoteServerService {

    @Override
    public PageResponse<RemoteServer> pageRemoteServer(RemoteServerRequest request) {
        QueryWrapper<RemoteServer> queryWrapper = new QueryWrapper<>();
        if (!StringUtils.isEmpty(request.getHost())) {
            queryWrapper.eq("host", request.getHost());
        }
        if (!StringUtils.isEmpty(request.getConnectionName())) {
            queryWrapper.like("connection_name", request.getConnectionName());
        }
        queryWrapper.orderBy(true, false, "create_time");
        // 指定需要的字段，排除 passwordHash
        queryWrapper.select("id", "host", "connection_name", "port", "username");
        IPage<RemoteServer> page = baseMapper.selectPage(new Page(request.getCurrent(), request.getSize()),
                queryWrapper);

        return PageUtil.convert(page);
    }

    @Override
    public void saveServer(RemoteServerRequest request) {
        checkServer(request);
        RemoteServer remoteServer = baseMapper
                .selectOne(new QueryWrapper<RemoteServer>().eq("host", request.getHost()));
        if (remoteServer != null) {
            throw new ClientException("远程服务器已存在");
        }
        // 如果数据库中已经有20条数据，则无法再存
        Long count = baseMapper.selectCount(new QueryWrapper<RemoteServer>());
        if (count >= 20) {
            throw new ClientException("远程服务器数量已达上限");
        }
        RemoteServer remoteServer1 = convertToRemoteServer(request);
        baseMapper.insert(remoteServer1);
    }

    @Override
    public void updateServerById(RemoteServerRequest request) {
        RemoteServer remoteServer = baseMapper.selectById(request.getId());
        if (remoteServer == null) {
            throw new ClientException("远程服务器id不存在");
        }
        if (request.getNewPassword() != null || request.getHost() != null || request.getUsername() != null) {
            if (request.getHost() == null) {
                request.setHost(remoteServer.getHost());
            }
            if (request.getPort() == null) {
                request.setPort(remoteServer.getPort());
            }
            String storedPassword = remoteServer.getPasswordHash();
            if (!checkPassword(request.getOldPassword(), storedPassword)) {
                throw new ClientException("原始密码错误");
            }
            checkServer(request);
        }
        RemoteServer remoteServer1 = convertToRemoteServer(request);
        baseMapper.updateById(remoteServer1);
    }

    @Override
    public void testConnection(RemoteServerRequest request) {
        Session session = null;
        try {
            session = JSchConnectUtil.getSession(request);
            if (session == null) {
                throw new ClientException("连接Linux失败");
            }
        } catch (Exception e) {
            throw new RuntimeException("连接Linux失败：" + e.getMessage());
        } finally {
            if (Objects.nonNull(session) && session.isConnected()) {
                session.disconnect();
            }
        }
    }

    private void checkServer(RemoteServerRequest request) {
        if (request == null) {
            throw new ClientException("远程服务器不能为空");
        }
        Session session = null;
        try {
            session = JSchConnectUtil.getSession(request);
            if (session == null) {
                throw new ClientException("无法连接服务器");
            }
        } catch (Exception e) {
            throw new ClientException("无法连接服务器：" + e.getMessage());
        } finally {
            if (Objects.nonNull(session) && session.isConnected()) {
                session.disconnect();
            }
        }
    }

    private RemoteServer convertToRemoteServer(RemoteServerRequest request) {
        RemoteServer remoteServer = new RemoteServer();
        remoteServer.setId(request.getId());
        remoteServer.setHost(request.getHost());
        remoteServer.setConnectionName(request.getConnectionName());
        remoteServer.setPort(request.getPort());
        remoteServer.setUsername(request.getUsername());
        if (request.getNewPassword() != null) {
            remoteServer.setPasswordHash(AesUtil.encrypt(request.getNewPassword()));
        }
        return remoteServer;
    }

    private static boolean checkPassword(String inputPassword, String storedHash) {
        return Objects.equals(inputPassword, AesUtil.decrypt(storedHash));
    }
}
