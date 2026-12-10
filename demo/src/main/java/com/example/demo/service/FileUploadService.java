package com.example.demo.service;

import com.example.demo.dto.FileUploadResponse;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;

/**
 * 文件上传服务接口
 * 提供布局图文件的上传、删除和验证功能
 */
public interface FileUploadService {
    
    /**
     * 上传布局图文件
     * 
     * @param file 上传的文件
     * @return 文件上传响应，包含 URL、文件名、文件大小和内容类型
     * @throws IOException 文件保存失败时抛出
     * @throws IllegalArgumentException 文件验证失败时抛出
     */
    FileUploadResponse uploadLayoutImage(MultipartFile file) throws IOException;
    
    /**
     * 删除文件
     * 
     * @param fileUrl 文件访问 URL
     */
    void deleteFile(String fileUrl);
    
    /**
     * 验证是否为有效的图片文件
     * 
     * @param file 待验证的文件
     * @return 如果是有效的图片文件返回 true，否则返回 false
     */
    boolean isValidImageFile(MultipartFile file);
}
