package com.example.demo.service;

import java.time.LocalDateTime;
import java.util.Map;

/**
 * 统计服务接口
 */
public interface StatisticsService {
    
    /**
     * 订单统计
     * 
     * @param startTime 开始时间
     * @param endTime 结束时间
     * @return 统计数据（总订单数、已支付订单数、已取消订单数）
     */
    Map<String, Object> getOrderStatistics(LocalDateTime startTime, LocalDateTime endTime);
    
    /**
     * 销售额统计
     * 
     * @param startTime 开始时间
     * @param endTime 结束时间
     * @param groupBy 分组方式（day-按日、week-按周、month-按月）
     * @return 销售额统计数据
     */
    Map<String, Object> getSalesStatistics(LocalDateTime startTime, LocalDateTime endTime, String groupBy);
    
    /**
     * 演唱会销售情况统计
     * 
     * @param concertId 演唱会ID
     * @return 销售情况（售票率、剩余票数、已售票数）
     */
    Map<String, Object> getConcertSalesStatistics(Integer concertId);
    
    /**
     * 用户统计
     * 
     * @param startTime 开始时间
     * @param endTime 结束时间
     * @return 用户统计数据（新增用户数、活跃用户数）
     */
    Map<String, Object> getUserStatistics(LocalDateTime startTime, LocalDateTime endTime);
    
    /**
     * 热门演唱会排行榜
     * 
     * @param limit 返回数量
     * @return 热门演唱会列表
     */
    Map<String, Object> getHotConcerts(Integer limit);
    /**
     * 获取总览统计数据（场馆、艺人、演唱会、订单、用户、退款、收入等）
     */
    Map<String, Object> getOverviewStatistics();
}
