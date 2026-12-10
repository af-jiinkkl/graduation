package com.example.demo.service;

import com.example.demo.entity.QrCode;

import java.util.List;

/**
 * 电子票服务接口
 */
public interface ETicketService {
    
    /**
     * 生成电子票
     * 
     * @param orderId 订单ID
     * @return 电子票二维码记录
     */
    QrCode generateETicket(Integer orderId);
    
    /**
     * 核销电子票
     * 
     * @param qrcodeContent 二维码内容（加密）
     * @param verifierId 核销员ID
     * @return 核销是否成功
     */
    boolean verifyETicket(String qrcodeContent, Integer verifierId);
    
    /**
     * 查询订单的电子票
     * 
     * @param orderId 订单ID
     * @return 电子票列表
     */
    List<QrCode> getETicketsByOrderId(Integer orderId);
    
    /**
     * 查询电子票详情（DTO）
     * 
     * @param ticketId 电子票ID
     * @return 电子票详情 DTO
     */
    com.example.demo.dto.ETicketDto getETicketDetail(Integer ticketId);
    
    /**
     * 查询用户的所有电子票
     * 
     * @param userId 用户ID
     * @return 电子票列表
     */
    List<QrCode> getETicketsByUserId(Integer userId);

    /**
     * 校验电子票是否属于指定用户（用于防止越权访问）
     *
     * @param ticketId 电子票ID
     * @param userId 用户ID
     * @return 是否属于该用户
     */
    boolean isTicketOwner(Integer ticketId, Integer userId);
}
