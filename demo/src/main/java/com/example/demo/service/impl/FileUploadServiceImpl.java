package com.example.demo.service.impl;

import com.example.demo.config.FileUploadProperties;
import com.example.demo.dto.FileUploadResponse;
import com.example.demo.service.FileUploadService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import javax.servlet.http.HttpServletRequest;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Arrays;
import java.util.List;
import java.util.UUID;

/**
 * 文件上传服务实现类
 * 实现布局图文件的上传、删除和验证功能
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class FileUploadServiceImpl implements FileUploadService {
    
    private final FileUploadProperties fileUploadProperties;
    private final HttpServletRequest request;
    
    /**
     * 允许的 MIME 类型列表
     */
    private static final List<String> ALLOWED_MIME_TYPES = Arrays.asList(
        "image/jpeg",
        "image/png"
    );
    
    @Override
    public FileUploadResponse uploadLayoutImage(MultipartFile file) throws IOException {
        // 验证文件
        validateFile(file);
        
        // 生成唯一文件名
        String originalFilename = file.getOriginalFilename();
        String uniqueFileName = generateUniqueFileName(originalFilename);
        
        // 确保上传目录存在
        String uploadDir = fileUploadProperties.getUploadDir();
        File directory = new File(uploadDir);
        if (!directory.exists()) {
            boolean created = directory.mkdirs();
            if (!created) {
                log.error("无法创建上传目录: {}", uploadDir);
                throw new IOException("无法创建上传目录");
            }
        }
        
        // 保存文件到文件系统
        Path targetPath = Paths.get(uploadDir, uniqueFileName);
        try {
            file.transferTo(targetPath.toFile());
            log.info("文件上传成功: {}", uniqueFileName);
        } catch (IOException e) {
            log.error("文件保存失败: {}", e.getMessage(), e);
            throw new IOException("文件保存失败: " + e.getMessage());
        }
        
        // 构建文件访问 URL
        String fileUrl = buildFileUrl(uniqueFileName);
        
        // 创建响应对象
        return FileUploadResponse.builder()
                .url(fileUrl)
                .fileName(uniqueFileName)
                .fileSize(file.getSize())
                .contentType(file.getContentType())
                .build();
    }
    
    @Override
    public void deleteFile(String fileUrl) {
        if (fileUrl == null || fileUrl.isEmpty()) {
            log.warn("文件 URL 为空，无法删除");
            return;
        }
        
        try {
            // 从 URL 中提取文件名
            String fileName = fileUrl.substring(fileUrl.lastIndexOf("/") + 1);
            String uploadDir = fileUploadProperties.getUploadDir();
            Path filePath = Paths.get(uploadDir, fileName);
            
            // 删除文件
            if (Files.exists(filePath)) {
                Files.delete(filePath);
                log.info("文件删除成功: {}", fileName);
            } else {
                log.warn("文件不存在: {}", fileName);
            }
        } catch (IOException e) {
            log.error("文件删除失败: {}", e.getMessage(), e);
        }
    }
    
    @Override
    public boolean isValidImageFile(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            return false;
        }
        
        // 检查文件大小
        if (file.getSize() > fileUploadProperties.getMaxSizeInBytes()) {
            return false;
        }
        
        // 检查文件扩展名
        String originalFilename = file.getOriginalFilename();
        if (originalFilename == null || originalFilename.isEmpty()) {
            return false;
        }
        
        String extension = getFileExtension(originalFilename);
        if (!fileUploadProperties.getAllowedExtensions().contains(extension.toLowerCase())) {
            return false;
        }
        
        // 检查 MIME 类型
        String contentType = file.getContentType();
        if (contentType == null || !ALLOWED_MIME_TYPES.contains(contentType)) {
            return false;
        }
        
        return true;
    }
    
    /**
     * 验证文件
     * 
     * @param file 待验证的文件
     * @throws IllegalArgumentException 文件验证失败时抛出
     */
    private void validateFile(MultipartFile file) {
        // 检查文件是否为空
        if (file == null || file.isEmpty()) {
            throw new IllegalArgumentException("文件不能为空");
        }
        
        // 检查文件大小
        if (file.getSize() > fileUploadProperties.getMaxSizeInBytes()) {
            throw new IllegalArgumentException("文件大小超过限制（最大 10MB）");
        }
        
        // 检查文件名
        String originalFilename = file.getOriginalFilename();
        if (originalFilename == null || originalFilename.isEmpty()) {
            throw new IllegalArgumentException("文件名无效");
        }
        
        // 检查文件扩展名
        String extension = getFileExtension(originalFilename);
        if (!fileUploadProperties.getAllowedExtensions().contains(extension.toLowerCase())) {
            throw new IllegalArgumentException("不支持的文件格式，仅支持 JPG、JPEG、PNG");
        }
        
        // 检查 MIME 类型
        String contentType = file.getContentType();
        if (contentType == null || !ALLOWED_MIME_TYPES.contains(contentType)) {
            throw new IllegalArgumentException("不支持的文件类型");
        }
    }
    
    /**
     * 生成唯一文件名
     * 格式：{timestamp}_{uuid}.{extension}
     * 
     * @param originalFilename 原始文件名
     * @return 唯一文件名
     */
    private String generateUniqueFileName(String originalFilename) {
        // 获取文件扩展名
        String extension = getFileExtension(originalFilename);
        
        // 生成时间戳
        long timestamp = System.currentTimeMillis();
        
        // 生成 UUID（去除连字符）
        String uuid = UUID.randomUUID().toString().replace("-", "");
        
        // 组合唯一文件名
        return timestamp + "_" + uuid + "." + extension;
    }
    
    /**
     * 构建文件访问 URL
     * 
     * @param fileName 文件名
     * @return 文件访问 URL
     */
    private String buildFileUrl(String fileName) {
        // 获取请求的协议、服务器地址和端口
        String scheme = request.getScheme(); // http 或 https
        String serverName = request.getServerName(); // 服务器地址
        int serverPort = request.getServerPort(); // 端口
        String contextPath = request.getContextPath(); // 上下文路径
        
        // 构建基础 URL
        StringBuilder url = new StringBuilder();
        url.append(scheme).append("://").append(serverName);
        
        // 如果不是默认端口，添加端口号
        if ((scheme.equals("http") && serverPort != 80) || 
            (scheme.equals("https") && serverPort != 443)) {
            url.append(":").append(serverPort);
        }
        
        // 添加上下文路径和文件路径
        url.append(contextPath).append("/uploads/").append(fileName);
        
        return url.toString();
    }
    
    /**
     * 获取文件扩展名
     * 
     * @param filename 文件名
     * @return 文件扩展名（不包含点号）
     */
    private String getFileExtension(String filename) {
        int lastDotIndex = filename.lastIndexOf(".");
        if (lastDotIndex == -1) {
            return "";
        }
        return filename.substring(lastDotIndex + 1);
    }
}
