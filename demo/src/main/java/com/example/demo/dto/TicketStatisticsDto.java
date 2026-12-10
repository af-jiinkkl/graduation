package com.example.demo.dto;

import com.alibaba.excel.annotation.ExcelProperty;
import lombok.Data;
import java.io.Serializable;

/**
 * 电子票统计 DTO
 */
@Data
public class TicketStatisticsDto implements Serializable {
    
    private static final long serialVersionUID = 1L;
    
    // 演唱会名称
    @ExcelProperty("演唱会名称")
    private String concertName;
    
    // 票档总数
    @ExcelProperty("总票数")
    private Integer totalTickets;
    
    // 售卖总数
    @ExcelProperty("已售票数")
    private Integer soldTickets;
    
    // 核销总数
    @ExcelProperty("已核销数")
    private Integer checkedTickets;
    
    // 销售额
    @ExcelProperty("总销售额")
    private java.math.BigDecimal totalSales;
}
