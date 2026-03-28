package com.appstore.controller;

import com.appstore.common.Result;
import com.appstore.entity.Version;
import com.appstore.service.VersionService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@Slf4j
@RestController
@RequestMapping("/api/apps")
@RequiredArgsConstructor
public class VersionController {

    private final VersionService versionService;

    @GetMapping("/{appId}/versions")
    public Result<List<Version>> getVersionList(
            @PathVariable Long appId,
            @RequestParam(required = false) String versionNumber,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate) {
        
        List<Version> versions = versionService.getVersionList(appId, versionNumber, startDate, endDate);
        return Result.success(versions);
    }
}
