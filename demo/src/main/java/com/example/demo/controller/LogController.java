package com.example.demo.controller;

import cn.dev33.satoken.annotation.SaCheckRole;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.demo.common.Result;
import com.example.demo.entity.OperationLog;
import com.example.demo.service.LogService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;

import com.alibaba.excel.EasyExcel;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.net.URLEncoder;

/**
 * 日志控制器
 */
@RestController
@RequestMapping("/logs")
public class LogController {
    
    @Autowired
    private LogService logService;
    
    /**
     * 查询操作日志
     */
    @GetMapping("/operations")
    @SaCheckRole("admin")
    public Result<Page<OperationLog>> getOperationLogs(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) Integer userId,
            @RequestParam(required = false) String operationType,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime startTime,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime endTime) {
        Page<OperationLog> logs = logService.getOperationLogs(pageNum, pageSize, userId, operationType, startTime, endTime);
        return Result.success(logs);
    }
    
    /**
     * 导出操作日志
     */
    @GetMapping("/export")
    @SaCheckRole("admin")
    public void exportLogs(HttpServletResponse response,
                           @RequestParam(required = false) Integer userId,
                           @RequestParam(required = false) String operationType,
                           @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime startTime,
                           @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime endTime) throws IOException {
        
        response.setContentType("application/vnd.ms-excel");
        response.setCharacterEncoding("utf-8");
        String fileName = URLEncoder.encode("操作日志", "UTF-8");
        response.setHeader("Content-disposition", "attachment;filename=" + fileName + ".xlsx");
        
        java.util.List<OperationLog> logs = logService.getAllOperationLogs(userId, operationType, startTime, endTime);
        EasyExcel.write(response.getOutputStream(), OperationLog.class).sheet("日志").doWrite(logs);
    }

    /**
     * 查询登录日志
     */
    @GetMapping("/logins")
    @SaCheckRole("admin")
    public Result<Page<OperationLog>> getLoginLogs(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) Integer userId,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime startTime,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime endTime) {
        Page<OperationLog> logs = logService.getLoginLogs(pageNum, pageSize, userId, startTime, endTime);
        return Result.success(logs);
    }
}
