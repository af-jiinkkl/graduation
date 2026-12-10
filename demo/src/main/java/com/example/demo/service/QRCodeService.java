package com.example.demo.service;

import java.awt.image.BufferedImage;

/**
 * 二维码服务接口
 */
public interface QRCodeService {
    
    /**
     * 生成二维码图片
     * 
     * @param content 二维码内容
     * @param width 图片宽度
     * @param height 图片高度
     * @return 二维码图片
     */
    BufferedImage generateQRCode(String content, int width, int height);
    
    /**
     * 解析二维码内容
     * 
     * @param image 二维码图片
     * @return 二维码内容
     */
    String parseQRCode(BufferedImage image);
    
    /**
     * 加密数据（AES-256）
     * 
     * @param data 原始数据
     * @return 加密后的数据（Base64编码）
     */
    String encrypt(String data);
    
    /**
     * 解密数据（AES-256）
     * 
     * @param encryptedData 加密的数据（Base64编码）
     * @return 解密后的原始数据
     */
    String decrypt(String encryptedData);
}
