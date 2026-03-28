package com.appstore.service;

import com.appstore.entity.App;
import com.appstore.entity.DownloadRecord;
import com.appstore.entity.Version;
import com.appstore.exception.BusinessException;
import com.appstore.mapper.AppMapper;
import com.appstore.mapper.DownloadRecordMapper;
import com.appstore.mapper.VersionMapper;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.ByteArrayOutputStream;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.util.List;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;

@Slf4j
@Service
@RequiredArgsConstructor
public class DownloadService {

    private final VersionMapper versionMapper;
    private final DownloadRecordMapper downloadRecordMapper;
    private final AppMapper appMapper;

    /**
     * 获取文件资源（不记录下载）
     */
    public Resource getFileResource(Long versionId) {
        Version version = versionMapper.selectById(versionId);
        if (version == null) {
            throw new BusinessException(404, "版本不存在");
        }

        try {
            // 动态生成示例ZIP文件
            App app = appMapper.selectById(version.getAppId());
            String appName = app != null ? app.getName() : "App";
            
            ByteArrayOutputStream baos = new ByteArrayOutputStream();
            try (ZipOutputStream zos = new ZipOutputStream(baos)) {
                // 设置不压缩，保持原始大小
                zos.setLevel(0);
                
                // 添加 README.txt
                ZipEntry entry = new ZipEntry("README.txt");
                zos.putNextEntry(entry);
                String content = String.format(
                    "AppStore Demo Download\n" +
                    "=======================\n\n" +
                    "Application: %s\n" +
                    "Version: %s\n" +
                    "Release Date: %s\n" +
                    "File Size: %s\n\n" +
                    "This is a demo file for testing purposes.\n" +
                    "In production, this would be the actual application package.\n",
                    appName,
                    version.getVersionNumber(),
                    version.getReleaseDate(),
                    version.getFileSize()
                );
                zos.write(content.getBytes(StandardCharsets.UTF_8));
                zos.closeEntry();
                
                // 添加 changelog.txt
                ZipEntry changelogEntry = new ZipEntry("changelog.txt");
                zos.putNextEntry(changelogEntry);
                String changelog = version.getChangelog() != null ? version.getChangelog() : "No changelog available.";
                zos.write(changelog.getBytes(StandardCharsets.UTF_8));
                zos.closeEntry();
                
                // 添加填充文件使ZIP达到约500KB
                ZipEntry paddingEntry = new ZipEntry("data.bin");
                zos.putNextEntry(paddingEntry);
                byte[] padding = new byte[500 * 1024]; // 500KB
                for (int i = 0; i < padding.length; i++) {
                    padding[i] = (byte) (i % 256);
                }
                zos.write(padding);
                zos.closeEntry();
            }
            
            byte[] zipBytes = baos.toByteArray();
            log.info("生成下载文件: versionId={}, size={} bytes", versionId, zipBytes.length);
            return new ByteArrayResource(zipBytes);
            
        } catch (Exception e) {
            log.error("获取文件资源失败: versionId={}", versionId, e);
            return null;
        }
    }

    /**
     * 记录下载（下载成功后调用）
     */
    @Transactional
    public void recordDownload(Long versionId, Long userId, String ipAddress) {
        Version version = versionMapper.selectById(versionId);
        if (version == null) {
            return;
        }

        // 记录下载
        DownloadRecord record = new DownloadRecord();
        record.setVersionId(versionId);
        record.setUserId(userId);
        record.setIpAddress(ipAddress);
        record.setDownloadTime(LocalDateTime.now());
        record.setStatus(1); // 1-成功
        downloadRecordMapper.insert(record);

        // 更新下载次数
        App app = appMapper.selectById(version.getAppId());
        if (app != null) {
            app.setDownloads(app.getDownloads() + 1);
            appMapper.updateById(app);
        }

        log.info("记录下载: versionId={}, userId={}, ip={}", versionId, userId, ipAddress);
    }

    public Version getVersionInfo(Long versionId) {
        Version version = versionMapper.selectById(versionId);
        if (version == null) {
            throw new BusinessException(404, "版本不存在");
        }
        return version;
    }

    /**
     * 获取用户下载历史
     */
    public List<DownloadRecord> getDownloadHistory(Long userId, Integer page, Integer size) {
        Page<DownloadRecord> pageParam = new Page<>(page, size);
        LambdaQueryWrapper<DownloadRecord> wrapper = new LambdaQueryWrapper<>();
        
        if (userId != null) {
            wrapper.eq(DownloadRecord::getUserId, userId);
        }
        wrapper.eq(DownloadRecord::getStatus, 1); // 只查询成功的下载
        wrapper.orderByDesc(DownloadRecord::getDownloadTime);
        
        Page<DownloadRecord> result = downloadRecordMapper.selectPage(pageParam, wrapper);
        
        // 填充版本和应用信息
        for (DownloadRecord record : result.getRecords()) {
            Version version = versionMapper.selectById(record.getVersionId());
            if (version != null) {
                record.setVersion(version);
                App app = appMapper.selectById(version.getAppId());
                if (app != null) {
                    record.setAppName(app.getName());
                    record.setAppIcon(app.getIcon());
                }
            }
        }
        
        return result.getRecords();
    }
}
