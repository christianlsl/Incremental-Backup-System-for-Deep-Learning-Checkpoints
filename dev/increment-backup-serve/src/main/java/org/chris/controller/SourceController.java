package org.chris.controller;

import org.chris.common.page.PageResponse;
import org.chris.common.result.Result;
import org.chris.common.result.Results;
import org.chris.entity.BackupSource;
import org.chris.entity.request.BackupSourceRequest;
import org.chris.service.BackupFileService;
import org.chris.service.BackupSourceService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/source")
public class SourceController {

    @Autowired
    private BackupSourceService sourceService;

    @Autowired
    private BackupFileService backupFileService;

    /**
     * 增添数据
     */
    @PostMapping("/save")
    public Result save(@RequestBody BackupSource backupSource) {
        sourceService.saveSource(backupSource);
        return Results.success();
    }

    /**
     * 查询数据
     */
    @PostMapping("/list")
    public Result<PageResponse<BackupSource>> list(@RequestBody BackupSourceRequest sourceRequest) {
        PageResponse<BackupSource> backupSourcePageResponse = sourceService.pageBackupSource(sourceRequest);
        return Results.success(backupSourcePageResponse);
    }

    /**
     * 删除数据
     */
    @DeleteMapping("/removeById")
    public Result removeById(Integer id) {
        backupFileService.deleteBackupFileBySourceId(id);
        sourceService.removeById(id);
        return Results.success();
    }

    /**
     * 删除数据
     */
    @PostMapping("/removeByIds")
    public Result removeByIds(@RequestBody List<Long> idList) {
        for (Long id : idList) {
            backupFileService.deleteBackupFileBySourceId(id);
        }
        sourceService.removeByIds(idList);
        return Results.success();
    }

    /**
     * 修改数据
     */
    @PostMapping("/update")
    public Result update(@RequestBody BackupSource source) {
        sourceService.checkSourceRelevant(source);
        sourceService.updateSourceById(source);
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
        return Results.success(sourceService.getById(id));
    }
}
