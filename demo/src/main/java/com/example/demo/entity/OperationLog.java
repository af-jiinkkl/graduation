package com.example.demo.entity;

import com.alibaba.excel.annotation.ExcelIgnore;
import com.alibaba.excel.annotation.ExcelProperty;
import com.alibaba.excel.annotation.format.DateTimeFormat;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonFormat;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 操作日志表
 */
@TableName("operation_log")
public class OperationLog implements Serializable {
    
    private static final long serialVersionUID = 1L;
    
    /**
     * 主键
     */
    @TableId(type = IdType.AUTO)
    @ExcelProperty("ID")
    private Integer id;
    
    /**
     * 操作用户ID
     */
    @ExcelProperty("用户ID")
    private Integer userId;
    
    /**
     * 操作类型（LOGIN-登录、ORDER-订单、PAYMENT-支付、ADMIN-管理员操作）
     */
    @ExcelProperty("操作类型")
    private String operationType;
    
    /**
     * 操作方法
     */
    @ExcelProperty("操作方法")
    private String method;
    
    /**
     * 操作参数
     */
    @ExcelProperty("操作参数")
    private String params;
    
    /**
     * 操作结果（SUCCESS-成功、FAIL-失败）
     */
    @ExcelProperty("操作结果")
    private String result;
    
    /**
     * 错误信息
     */
    @ExcelProperty("错误信息")
    private String errorMsg;
    
    /**
     * IP地址
     */
    @ExcelProperty("IP地址")
    private String ipAddress;
    
    /**
     * 操作时间
     */
    @ExcelProperty("操作时间")
    @DateTimeFormat("yyyy-MM-dd HH:mm:ss")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime operationTime;
    
    /**
     * 执行时长（毫秒）
     */
    @ExcelProperty("耗时(ms)")
    private Long duration;
    
    // Getters and Setters
    
    public Integer getId() {
        return id;
    }
    
    public void setId(Integer id) {
        this.id = id;
    }
    
    public Integer getUserId() {
        return userId;
    }
    
    public void setUserId(Integer userId) {
        this.userId = userId;
    }
    
    public String getOperationType() {
        return operationType;
    }
    
    public void setOperationType(String operationType) {
        this.operationType = operationType;
    }
    
    public String getMethod() {
        return method;
    }
    
    public void setMethod(String method) {
        this.method = method;
    }
    
    public String getParams() {
        return params;
    }
    
    public void setParams(String params) {
        this.params = params;
    }
    
    public String getResult() {
        return result;
    }
    
    public void setResult(String result) {
        this.result = result;
    }
    
    public String getErrorMsg() {
        return errorMsg;
    }
    
    public void setErrorMsg(String errorMsg) {
        this.errorMsg = errorMsg;
    }
    
    public String getIpAddress() {
        return ipAddress;
    }
    
    public void setIpAddress(String ipAddress) {
        this.ipAddress = ipAddress;
    }
    
    public LocalDateTime getOperationTime() {
        return operationTime;
    }
    
    public void setOperationTime(LocalDateTime operationTime) {
        this.operationTime = operationTime;
    }
    
    public Long getDuration() {
        return duration;
    }
    
    public void setDuration(Long duration) {
        this.duration = duration;
    }
}
