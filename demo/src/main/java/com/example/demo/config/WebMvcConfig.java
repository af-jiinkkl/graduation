package com.example.demo.config;

import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Configuration;
import org.springframework.lang.NonNull;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;
import org.springframework.beans.factory.annotation.Autowired;

/**
 * Web MVC 配置类
 * 配置静态资源访问路径
 */
@Configuration
@RequiredArgsConstructor
public class WebMvcConfig implements WebMvcConfigurer {
    
    private final FileUploadProperties fileUploadProperties;
    
    @Autowired
    private RateLimitInterceptor rateLimitInterceptor;
    
    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        // 注册 IP 限流拦截器，拦截所有接口
        registry.addInterceptor(rateLimitInterceptor)
                .addPathPatterns("/**")
                .excludePathPatterns("/uploads/**"); // 排除静态资源
    }

    /**
     * 配置静态资源映射
     * 将 /uploads/** 映射到文件上传目录
     */
    @Override
    public void addResourceHandlers(@NonNull ResourceHandlerRegistry registry) {
        // 获取上传目录路径
        String uploadDir = fileUploadProperties.getUploadDir();
        
        // 确保路径以 file: 协议开头
        String resourceLocation = "file:" + uploadDir + "/";
        
        // 配置资源映射
        registry.addResourceHandler("/uploads/**")
                .addResourceLocations(resourceLocation);
    }
}
