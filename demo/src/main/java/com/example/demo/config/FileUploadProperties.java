package com.example.demo.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

import java.util.Arrays;
import java.util.List;

/**
 * 文件上传配置属性
 * 从 application.yml 中读取 file 前缀的配置
 */
@Data
@Component
@ConfigurationProperties(prefix = "file")
public class FileUploadProperties {
    
    /**
     * 文件上传目录路径
     */
    private String uploadDir = "./uploads";
    
    /**
     * 最大文件大小限制（如 10MB）
     */
    private String maxSize = "10MB";
    
    /**
     * 允许的文件扩展名列表
     */
    private List<String> allowedExtensions = Arrays.asList("jpg", "jpeg", "png");
    
    /**
     * 获取最大文件大小（字节）
     * 将配置的字符串格式（如 "10MB"）转换为字节数
     */
    public long getMaxSizeInBytes() {
        String size = maxSize.toUpperCase();
        if (size.endsWith("MB")) {
            return Long.parseLong(size.replace("MB", "").trim()) * 1024 * 1024;
        } else if (size.endsWith("KB")) {
            return Long.parseLong(size.replace("KB", "").trim()) * 1024;
        } else if (size.endsWith("GB")) {
            return Long.parseLong(size.replace("GB", "").trim()) * 1024 * 1024 * 1024;
        }
        // 默认按字节处理
        return Long.parseLong(size);
    }
}
