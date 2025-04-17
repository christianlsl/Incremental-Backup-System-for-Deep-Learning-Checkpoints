package org.chris.controller;

import org.chris.common.errorcode.BaseErrorCode;
import org.chris.common.exception.ServiceException;
import org.chris.common.page.PageResponse;
import org.chris.common.result.Result;
import org.chris.common.result.Results;
import org.chris.common.utils.JSchConnectUtil;
import org.chris.entity.BackupFile;
import org.chris.entity.request.BackupFileRequest;
import org.chris.service.BackupFileService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.util.UriUtils;

import java.nio.charset.StandardCharsets;
import java.util.List;

@RestController
@RequestMapping("/file")
public class FileController {

    @Autowired
    private BackupFileService fileService;

    /**
     * 增添数据
     */
    @PostMapping("/save")
    public Result save(@RequestBody BackupFile backupFile) {
        fileService.save(backupFile);
        return Results.success();
    }

    /**
     * 查询数据
     */
    @PostMapping("/list")
    public Result<PageResponse<BackupFile>> list(@RequestBody BackupFileRequest request) {
        PageResponse<BackupFile> backupTargetPageResponse = fileService.pageBackupFileV3(request, true);
        return Results.success(backupTargetPageResponse);
    }

    /**
     * 删除数据
     */
    @DeleteMapping("/removeById")
    public Result removeById(Integer id) {
        fileService.removeById(id);
        return Results.success();
    }

    /**
     * 删除数据
     */
    @PostMapping("/removeByIds")
    public Result removeByIds(@RequestBody List<Long> idList) {
        fileService.removeByIds(idList);
        return Results.success();
    }

    /**
     * 修改数据
     */
    @PostMapping("/update")
    public Result update(@RequestBody BackupFile file) {
        fileService.updateById(file);
        return Results.success();
    }

    /**
     * 根据id获取数据源
     *
     * @param id
     * @return
     */
    @GetMapping("/getById/{id}")
    public Result getById(@PathVariable Long id) {
        return Results.success(fileService.getById(id));
    }

    /**
     * 根据数据源ID和父ID查询出所有 fileMessage 数据
     *
     * @param sourceId
     * @param fatherId
     * @return
     */
    @GetMapping("/listChildrenBySourceIdAndFatherId")
    public Result listChildrenBySourceIdAndFatherId(@RequestParam("sourceId") Long sourceId,
            @RequestParam("fatherId") Long fatherId) {
        List<BackupFile> messageList = fileService.listChildrenBySourceIdAndFatherId(sourceId, fatherId);
        return Results.success(messageList);
    }

    @GetMapping("/getView")
    public Result getView(@RequestParam("backupFileId") String backupFileId) {
        BackupFile backupFile = fileService.getById(backupFileId);
        String filePath;
        if (backupFile.getTargetServerId() == null) {
            filePath = backupFile.getTargetFilePath();
        } else if (backupFile.getSourceServerId() == null) {
            filePath = backupFile.getSourceFilePath();
        } else {
            return Results.failure("无法分析远程服务器上的文件，请备份至本地");
        }
        if (fileService.getView(filePath)) {
            return Results.success("http://127.0.0.1:35592/?modelFile=" + filePath);
        }
        return Results.failure();
    }
}
