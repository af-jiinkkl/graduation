package com.example.demo.service;

import com.example.demo.dto.TicketStatisticsDto;
import java.util.List;

public interface TicketStatisticsService {
    
    /**
     * 获取电子票统计数据
     * @param concertName 演唱会名称（可选）
     * @return 统计列表
     */
    List<TicketStatisticsDto> getTicketStatistics(String concertName);
    
    /**
     * 获取所有统计数据（用于导出）
     */
    List<TicketStatisticsDto> getAllTicketStatistics();
}
