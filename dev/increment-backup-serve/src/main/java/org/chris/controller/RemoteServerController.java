package org.chris.controller;

import org.chris.common.page.PageResponse;
import org.chris.common.result.Result;
import org.chris.common.result.Results;
import org.chris.entity.RemoteServer;
import org.chris.entity.request.RemoteServerRequest;
import org.chris.service.RemoteServerService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/remoteServer")
public class RemoteServerController {

    @Autowired
    private RemoteServerService remoteServerService;

    @PostMapping("/save")
    public Result save(@RequestBody RemoteServerRequest request) {
        remoteServerService.saveServer(request);
        return Results.success();
    }

    @PostMapping("/list")
    public Result<PageResponse<RemoteServer>> list(@RequestBody RemoteServerRequest request) {
        PageResponse<RemoteServer> ServerPageResponse = remoteServerService.pageRemoteServer(request);
        return Results.success(ServerPageResponse);
    }

    @DeleteMapping("/removeById")
    public Result removeById(@RequestParam(value = "id") Long id) {
        remoteServerService.removeById(id);
        return Results.success();
    }

    @PostMapping("/update")
    public Result update(@RequestBody RemoteServerRequest request) {
        remoteServerService.updateServerById(request);
        return Results.success();
    }

    // 检查是否可以连接服务器
    @PostMapping("/testConnection")
    public Result testConnection(@RequestBody RemoteServerRequest request) {
        remoteServerService.testConnection(request);
        return Results.success();
    }
}
