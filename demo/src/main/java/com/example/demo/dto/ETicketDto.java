package com.example.demo.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 电子票详情 DTO
 */
@Data
public class ETicketDto {
    
    /**
     * 电子票ID
     */
    private Integer ticketId;
    
    /**
     * 订单号
     */
    private String orderNo;
    
    /**
     * 演唱会名称
     */
    private String concertTitle;
    
    /**
     * 演出场馆
     */
    private String venueName;
    
    /**
     * 演出地址
     */
    private String venueAddress;
    
    /**
     * 演出时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime startTime;
    
    /**
     * 票档名称
     */
    private String fareName;
    
    /**
     * 二维码内容
     */
    private String qrcodeContent;
    
    /**
     * 票号
     */
    private String ticketNo;
    
    /**
     * 购买人
     */
    private String userName;
    
    /**
     * 状态：0-未使用，1-已核销
     */
    private Integer status;
    
    /**
     * 订单状态：0-待支付，1-已支付，2-已取消，3-退款中，4-已退款，5-退款失败，6-已核销
     */
    private Integer orderStatus;
}
