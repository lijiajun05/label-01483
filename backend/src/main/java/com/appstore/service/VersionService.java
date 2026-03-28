package com.appstore.service;

import com.appstore.entity.Version;
import com.appstore.exception.BusinessException;
import com.appstore.mapper.VersionMapper;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.time.LocalDate;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class VersionService {

    private final VersionMapper versionMapper;

    public List<Version> getVersionList(Long appId, String versionNumber, 
                                         LocalDate startDate, LocalDate endDate) {
        LambdaQueryWrapper<Version> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Version::getAppId, appId);
        
        // 版本号筛选
        if (StringUtils.hasText(versionNumber)) {
            wrapper.like(Version::getVersionNumber, versionNumber);
        }
        
        // 日期范围筛选
        if (startDate != null) {
            wrapper.ge(Version::getReleaseDate, startDate);
        }
        if (endDate != null) {
            wrapper.le(Version::getReleaseDate, endDate);
        }
        
        // 按发布日期倒序排列
        wrapper.orderByDesc(Version::getReleaseDate);
        
        List<Version> versions = versionMapper.selectList(wrapper);
        
        log.info("查询版本列表: appId={}, count={}", appId, versions.size());
        
        return versions;
    }

    public Version getVersionById(Long versionId) {
        Version version = versionMapper.selectById(versionId);
        if (version == null) {
            throw new BusinessException(404, "版本不存在");
        }
        return version;
    }
}
