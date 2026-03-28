package com.appstore.controller;

import com.appstore.common.Result;
import com.appstore.entity.DownloadRecord;
import com.appstore.entity.Version;
import com.appstore.service.DownloadService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.List;

@Slf4j
@RestController
@RequestMapping("/api/download")
@RequiredArgsConstructor
public class DownloadController {

    private final DownloadService downloadService;

    @GetMapping("/{versionId}")
    public void downloadFile(
            @PathVariable Long versionId,
            @RequestHeader(value = "Range", required = false) String rangeHeader,
            HttpServletRequest request,
            HttpServletResponse response) {
        
        Version version = downloadService.getVersionInfo(versionId);
        
        // 生成下载文件名
        String fileName = "app-" + version.getVersionNumber() + ".zip";
        String encodedFileName = URLEncoder.encode(fileName, StandardCharsets.UTF_8);
        
        // 获取文件资源
        Resource resource = downloadService.getFileResource(versionId);
        
        if (resource == null) {
            response.setStatus(HttpServletResponse.SC_NOT_FOUND);
            try {
                response.setContentType("application/json;charset=UTF-8");
                response.getWriter().write("{\"code\":404,\"message\":\"文件不存在\"}");
            } catch (IOException e) {
                log.error("写入响应失败", e);
            }
            return;
        }
        
        try {
            long fileLength = resource.contentLength();
            
            // 设置通用响应头
            response.setHeader(HttpHeaders.CONTENT_DISPOSITION, 
                    "attachment; filename=\"" + encodedFileName + "\"; filename*=UTF-8''" + encodedFileName);
            response.setHeader(HttpHeaders.ACCEPT_RANGES, "bytes");
            response.setContentType("application/octet-stream");
            
            long start = 0;
            long end = fileLength - 1;
            
            // 处理断点续传
            if (rangeHeader != null && rangeHeader.startsWith("bytes=")) {
                String range = rangeHeader.substring(6);
                String[] ranges = range.split("-");
                
                start = Long.parseLong(ranges[0]);
                if (ranges.length > 1 && !ranges[1].isEmpty()) {
                    end = Long.parseLong(ranges[1]);
                }
                
                if (start >= fileLength) {
                    response.setStatus(HttpServletResponse.SC_REQUESTED_RANGE_NOT_SATISFIABLE);
                    response.setHeader(HttpHeaders.CONTENT_RANGE, "bytes */" + fileLength);
                    return;
                }
                
                end = Math.min(end, fileLength - 1);
                
                long contentLength = end - start + 1;
                response.setStatus(HttpServletResponse.SC_PARTIAL_CONTENT);
                response.setHeader(HttpHeaders.CONTENT_RANGE, "bytes " + start + "-" + end + "/" + fileLength);
                response.setContentLengthLong(contentLength);
            } else {
                response.setStatus(HttpServletResponse.SC_OK);
                response.setContentLengthLong(fileLength);
            }
            
            // 写入文件内容（不在这里记录下载，由前端确认后记录）
            try (InputStream inputStream = resource.getInputStream();
                 OutputStream outputStream = response.getOutputStream()) {
                
                if (start > 0) {
                    inputStream.skip(start);
                }
                
                long bytesToWrite = end - start + 1;
                byte[] buffer = new byte[8192];
                long totalWritten = 0;
                int bytesRead;
                
                while (totalWritten < bytesToWrite && 
                       (bytesRead = inputStream.read(buffer, 0, 
                           (int) Math.min(buffer.length, bytesToWrite - totalWritten))) != -1) {
                    outputStream.write(buffer, 0, bytesRead);
                    totalWritten += bytesRead;
                }
                
                outputStream.flush();
            }
            
        } catch (IOException e) {
            log.warn("下载中断: versionId={}, error={}", versionId, e.getMessage());
        }
    }

    /**
     * 前端下载成功后调用此接口确认，记录下载
     */
    @PostMapping("/{versionId}/confirm")
    public Result<Void> confirmDownload(
            @PathVariable Long versionId,
            HttpServletRequest request) {
        String ipAddress = getClientIp(request);
        Long userId = (Long) request.getAttribute("userId");
        
        downloadService.recordDownload(versionId, userId, ipAddress);
        log.info("下载确认: versionId={}, userId={}, ip={}", versionId, userId, ipAddress);
        
        return Result.success(null);
    }

    @GetMapping("/{versionId}/info")
    public Result<Version> getDownloadInfo(@PathVariable Long versionId) {
        Version version = downloadService.getVersionInfo(versionId);
        return Result.success(version);
    }

    @GetMapping("/history")
    public Result<List<DownloadRecord>> getDownloadHistory(
            HttpServletRequest request,
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "20") Integer size) {
        Long userId = (Long) request.getAttribute("userId");
        List<DownloadRecord> history = downloadService.getDownloadHistory(userId, page, size);
        return Result.success(history);
    }

    private String getClientIp(HttpServletRequest request) {
        String ip = request.getHeader("X-Forwarded-For");
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("Proxy-Client-IP");
        }
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("WL-Proxy-Client-IP");
        }
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getRemoteAddr();
        }
        if (ip != null && ip.contains(",")) {
            ip = ip.split(",")[0].trim();
        }
        return ip;
    }
}
