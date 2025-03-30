package org.chris.service;

import com.baomidou.mybatisplus.extension.service.IService;
import org.chris.common.page.PageResponse;
import org.chris.entity.RemoteServer;
import org.chris.entity.request.RemoteServerRequest;

public interface RemoteServerService extends IService<RemoteServer> {

    PageResponse<RemoteServer> pageRemoteServer(RemoteServerRequest serverRequest);

    void saveServer(RemoteServerRequest request);

    void updateServerById(RemoteServerRequest request);

    void testConnection(RemoteServerRequest request);
}
