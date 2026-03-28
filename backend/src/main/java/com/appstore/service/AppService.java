package com.appstore.service;

import com.appstore.common.PageResult;
import com.appstore.entity.App;
import com.appstore.entity.QuickLink;
import com.appstore.entity.Version;
import com.appstore.exception.BusinessException;
import com.appstore.mapper.AppMapper;
import com.appstore.mapper.QuickLinkMapper;
import com.appstore.mapper.VersionMapper;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class AppService {

    private final AppMapper appMapper;
    private final VersionMapper versionMapper;
    private final QuickLinkMapper quickLinkMapper;

    public PageResult<App> getAppList(Integer page, Integer size, String keyword, 
                                       String category, String sortBy, String sortOrder) {
        Page<App> pageParam = new Page<>(page, size);
        
        LambdaQueryWrapper<App> wrapper = new LambdaQueryWrapper<>();
        
        // 关键词搜索
        if (StringUtils.hasText(keyword)) {
            wrapper.and(w -> w.like(App::getName, keyword)
                    .or()
                    .like(App::getDescription, keyword));
        }
        
        // 分类筛选
        if (StringUtils.hasText(category)) {
            wrapper.eq(App::getCategory, category);
        }
        
        // 排序
        if ("downloads".equals(sortBy)) {
            if ("asc".equals(sortOrder)) {
                wrapper.orderByAsc(App::getDownloads);
            } else {
                wrapper.orderByDesc(App::getDownloads);
            }
        } else {
            // 默认按更新时间排序
            if ("asc".equals(sortOrder)) {
                wrapper.orderByAsc(App::getUpdateTime);
            } else {
                wrapper.orderByDesc(App::getUpdateTime);
            }
        }
        
        Page<App> result = appMapper.selectPage(pageParam, wrapper);
        
        // 填充最新版本和快速链接
        result.getRecords().forEach(this::fillAppExtras);
        
        log.info("查询APP列表: page={}, size={}, keyword={}, category={}, total={}", 
                page, size, keyword, category, result.getTotal());
        
        return PageResult.of(result.getTotal(), page, size, result.getRecords());
    }

    public App getAppDetail(Long id) {
        App app = appMapper.selectById(id);
        if (app == null) {
            throw new BusinessException(404, "应用不存在");
        }
        
        fillAppExtras(app);
        
        // 获取所有版本
        LambdaQueryWrapper<Version> versionWrapper = new LambdaQueryWrapper<>();
        versionWrapper.eq(Version::getAppId, id)
                .orderByDesc(Version::getReleaseDate);
        app.setVersions(versionMapper.selectList(versionWrapper));
        
        log.info("查询APP详情: id={}, name={}", id, app.getName());
        
        return app;
    }

    public List<String> getCategories() {
        LambdaQueryWrapper<App> wrapper = new LambdaQueryWrapper<>();
        wrapper.select(App::getCategory)
                .groupBy(App::getCategory);
        return appMapper.selectList(wrapper).stream()
                .map(App::getCategory)
                .distinct()
                .toList();
    }

    private void fillAppExtras(App app) {
        // 获取最新版本
        LambdaQueryWrapper<Version> versionWrapper = new LambdaQueryWrapper<>();
        versionWrapper.eq(Version::getAppId, app.getId())
                .orderByDesc(Version::getReleaseDate)
                .last("LIMIT 1");
        Version latestVersion = versionMapper.selectOne(versionWrapper);
        if (latestVersion != null) {
            app.setLatestVersion(latestVersion.getVersionNumber());
        }
        
        // 获取快速链接
        LambdaQueryWrapper<QuickLink> linkWrapper = new LambdaQueryWrapper<>();
        linkWrapper.eq(QuickLink::getAppId, app.getId())
                .orderByAsc(QuickLink::getSortOrder);
        app.setQuickLinks(quickLinkMapper.selectList(linkWrapper));
    }
}
