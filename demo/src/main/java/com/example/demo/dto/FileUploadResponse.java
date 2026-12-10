package com.example.demo.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

/**
 * 文件上传响应对象
 * 包含上传成功后的文件信息
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class FileUploadResponse implements Serializable {
    
    private static final long serialVersionUID = 1L;
    
    /**
     * 文件访问 URL
     */
    private String url;
    
    /**
     * 文件名（服务器保存的唯一文件名）
     */
    private String fileName;
    
    /**
     * 文件大小（字节）
     */
    private Long fileSize;
    
    /**
     * 文件内容类型（MIME 类型）
     */
    private String contentType;
}
