package com.example.demo.entity;

import com.alibaba.excel.annotation.ExcelProperty;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.alibaba.excel.annotation.format.DateTimeFormat;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 订单表
 */
@TableName("`order`")
public class Order implements Serializable {
    
    private static final long serialVersionUID = 1L;
    
    /**
     * 唯一标识符，主键
     */
    @TableId(type = IdType.AUTO)
    @ExcelProperty("订单ID")
    private Integer id;
    
    /**
     * 商户订单号
     */
    @ExcelProperty("订单编号")
    private String orderNo;
    
    /**
     * 购买总数量
     */
    @ExcelProperty("数量")
    private Integer quantity;
    
    /**
     * 订单金额
     */
    @ExcelProperty("金额")
    private BigDecimal amount;
    
    /**
     * 订单标题
     */
    @ExcelProperty("商品名称")
    private String subject;
    
    /**
     * 订单描述
     */
    @ExcelProperty("描述")
    private String body;
    
    /**
     * 订单状态：0-待支付，1-支付成功，2-支付关闭
     */
    @ExcelProperty("状态")
    private Integer status;
    
    /**
     * 创建时间
     */
    @ExcelProperty("下单时间")
    @DateTimeFormat("yyyy-MM-dd HH:mm:ss")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createTime;
    
    /**
     * 更新时间
     */
    @ExcelProperty("更新时间")
    @DateTimeFormat("yyyy-MM-dd HH:mm:ss")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime updateTime;
    
    /**
     * 二维码唯一标识
     */
    private String qrCodeToken;
    
    // Getters and Setters
    
    public Integer getId() {
        return id;
    }
    
    public void setId(Integer id) {
        this.id = id;
    }
    
    public String getOrderNo() {
        return orderNo;
    }
    
    public void setOrderNo(String orderNo) {
        this.orderNo = orderNo;
    }
    
    public Integer getQuantity() {
        return quantity;
    }
    
    public void setQuantity(Integer quantity) {
        this.quantity = quantity;
    }
    
    public BigDecimal getAmount() {
        return amount;
    }
    
    public void setAmount(BigDecimal amount) {
        this.amount = amount;
    }
    
    public String getSubject() {
        return subject;
    }
    
    public void setSubject(String subject) {
        this.subject = subject;
    }
    
    public String getBody() {
        return body;
    }
    
    public void setBody(String body) {
        this.body = body;
    }
    
    public Integer getStatus() {
        return status;
    }
    
    public void setStatus(Integer status) {
        this.status = status;
    }
    
    public LocalDateTime getCreateTime() {
        return createTime;
    }
    
    public void setCreateTime(LocalDateTime createTime) {
        this.createTime = createTime;
    }
    
    public LocalDateTime getUpdateTime() {
        return updateTime;
    }
    
    public void setUpdateTime(LocalDateTime updateTime) {
        this.updateTime = updateTime;
    }
    
    public String getQrCodeToken() {
        return qrCodeToken;
    }
    
    public void setQrCodeToken(String qrCodeToken) {
        this.qrCodeToken = qrCodeToken;
    }
}
