package com.example.demo.controller;

import cn.dev33.satoken.annotation.SaCheckRole;
import com.alibaba.excel.EasyExcel;
import com.example.demo.common.Result;
import com.example.demo.dto.TicketStatisticsDto;
import com.example.demo.service.TicketStatisticsService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.net.URLEncoder;
import java.util.List;

/**
 * 管理员统计控制器
 */
@RestController
@RequestMapping("/admin")
@SaCheckRole("admin")
public class AdminStatisticsController {

    @Autowired
    private TicketStatisticsService ticketStatisticsService;

    /**
     * 获取电子票统计数据
     */
    @GetMapping("/tickets/statistics")
    public Result<List<TicketStatisticsDto>> getTicketStatistics(@RequestParam(required = false) String concertName) {
        List<TicketStatisticsDto> stats = ticketStatisticsService.getTicketStatistics(concertName);
        return Result.success(stats);
    }

    /**
     * 导出电子票统计数据
     */
    @GetMapping("/tickets/export")
    public void exportTicketStatistics(HttpServletResponse response) throws IOException {
        response.setContentType("application/vnd.ms-excel");
        response.setCharacterEncoding("utf-8");
        String fileName = URLEncoder.encode("电子票统计", "UTF-8");
        response.setHeader("Content-disposition", "attachment;filename=" + fileName + ".xlsx");
        
        List<TicketStatisticsDto> stats = ticketStatisticsService.getAllTicketStatistics();
        EasyExcel.write(response.getOutputStream(), TicketStatisticsDto.class).sheet("统计数据").doWrite(stats);
    }
}
