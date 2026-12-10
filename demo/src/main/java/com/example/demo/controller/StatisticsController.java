package com.example.demo.controller;

import cn.dev33.satoken.annotation.SaCheckRole;
import com.example.demo.common.Result;
import com.example.demo.service.StatisticsService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.Map;

/**
 * 统计控制器
 */
@RestController
@RequestMapping("/statistics")
public class StatisticsController {
    
    @Autowired
    private StatisticsService statisticsService;
    
    /**
     * 获取总览统计数据
     */
    @GetMapping("/overview")
    @SaCheckRole("admin")
    public Result<Map<String, Object>> getOverviewStatistics() {
        Map<String, Object> statistics = statisticsService.getOverviewStatistics();
        return Result.success(statistics);
    }
    
    /**
     * 订单统计
     */
    @GetMapping("/orders")
    @SaCheckRole("admin")
    public Result<Map<String, Object>> getOrderStatistics(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime startTime,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime endTime) {
        Map<String, Object> statistics = statisticsService.getOrderStatistics(startTime, endTime);
        return Result.success(statistics);
    }
    
    /**
     * 销售额统计
     */
    @GetMapping("/sales")
    @SaCheckRole("admin")
    public Result<Map<String, Object>> getSalesStatistics(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime startTime,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime endTime,
            @RequestParam(defaultValue = "day") String groupBy) {
        Map<String, Object> statistics = statisticsService.getSalesStatistics(startTime, endTime, groupBy);
        return Result.success(statistics);
    }
    
    /**
     * 演唱会销售统计
     */
    @GetMapping("/concerts/{concertId}")
    @SaCheckRole("admin")
    public Result<Map<String, Object>> getConcertSalesStatistics(@PathVariable Integer concertId) {
        Map<String, Object> statistics = statisticsService.getConcertSalesStatistics(concertId);
        return Result.success(statistics);
    }
    
    /**
     * 用户统计
     */
    @GetMapping("/users")
    @SaCheckRole("admin")
    public Result<Map<String, Object>> getUserStatistics(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime startTime,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime endTime) {
        Map<String, Object> statistics = statisticsService.getUserStatistics(startTime, endTime);
        return Result.success(statistics);
    }
    
    /**
     * 热门演唱会排行榜
     */
    @GetMapping("/hot-concerts")
    public Result<Map<String, Object>> getHotConcerts(
            @RequestParam(defaultValue = "10") Integer limit) {
        Map<String, Object> hotConcerts = statisticsService.getHotConcerts(limit);
        return Result.success(hotConcerts);
    }
}
