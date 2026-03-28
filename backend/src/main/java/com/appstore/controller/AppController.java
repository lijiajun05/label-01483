package com.appstore.controller;

import com.appstore.common.PageResult;
import com.appstore.common.Result;
import com.appstore.entity.App;
import com.appstore.service.AppService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Slf4j
@RestController
@RequestMapping("/api/apps")
@RequiredArgsConstructor
public class AppController {

    private final AppService appService;

    @GetMapping
    public Result<PageResult<App>> getAppList(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer size,
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) String category,
            @RequestParam(defaultValue = "updateTime") String sortBy,
            @RequestParam(defaultValue = "desc") String sortOrder) {
        
        PageResult<App> result = appService.getAppList(page, size, keyword, category, sortBy, sortOrder);
        return Result.success(result);
    }

    @GetMapping("/{id}")
    public Result<App> getAppDetail(@PathVariable Long id) {
        App app = appService.getAppDetail(id);
        return Result.success(app);
    }

    @GetMapping("/categories")
    public Result<List<String>> getCategories() {
        List<String> categories = appService.getCategories();
        return Result.success(categories);
    }
}
