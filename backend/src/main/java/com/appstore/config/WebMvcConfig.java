package com.appstore.config;

import com.appstore.interceptor.AuthInterceptor;
import com.appstore.interceptor.RateLimitInterceptor;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
@RequiredArgsConstructor
public class WebMvcConfig implements WebMvcConfigurer {

    private final AuthInterceptor authInterceptor;
    private final RateLimitInterceptor rateLimitInterceptor;

    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        // 静态图片资源 - 前端通过代理访问 /api/images -> 后端 /images
        registry.addResourceHandler("/images/**")
                .addResourceLocations("classpath:/static/images/");
        
        // 下载文件资源
        registry.addResourceHandler("/downloads/**")
                .addResourceLocations("classpath:/static/downloads/");
    }

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        // 限流拦截器 - 应用于所有API
        registry.addInterceptor(rateLimitInterceptor)
                .addPathPatterns("/api/**");

        // 认证拦截器 - 需要登录的接口
        registry.addInterceptor(authInterceptor)
                .addPathPatterns("/api/download/**")           // 下载需要登录
                .addPathPatterns("/api/user/profile/**")       // 用户信息需要登录
                .excludePathPatterns("/api/user/login")        // 登录不需要认证
                .excludePathPatterns("/api/user/register")     // 注册不需要认证
                .excludePathPatterns("/api/apps/**")           // 应用列表公开
                .excludePathPatterns("/api/versions/**");      // 版本信息公开
    }
}
