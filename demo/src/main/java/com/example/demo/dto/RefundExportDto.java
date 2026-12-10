package com.example.demo.dto;

import com.alibaba.excel.annotation.ExcelProperty;
import com.alibaba.excel.annotation.format.DateTimeFormat;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 退款导出 DTO
 */
@Data
public class RefundExportDto implements Serializable {
    
    private static final long serialVersionUID = 1L;
    
    @ExcelProperty("退款ID")
    private Integer id;
    
    @ExcelProperty("订单号")
    private String orderNo;
    
    @ExcelProperty("演唱会名称")
    private String concertName;
    
    @ExcelProperty("用户账号")
    private String userAccount;
    
    @ExcelProperty("退款金额")
    private BigDecimal amount;
    
    @ExcelProperty("退款原因")
    private String reason;
    
    @ExcelProperty("状态")
    private String statusText; // 已转换的状态文本
    
    @ExcelProperty("申请时间")
    @DateTimeFormat("yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createTime;
    
    @ExcelProperty("处理时间")
    @DateTimeFormat("yyyy-MM-dd HH:mm:ss")
    private LocalDateTime updateTime;
    
    @ExcelProperty("备注")
    private String remark;
}
