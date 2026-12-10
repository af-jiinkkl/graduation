package com.example.demo.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.demo.entity.OperationLog;
import com.example.demo.mapper.OperationLogMapper;
import com.example.demo.service.LogService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

/**
 * 日志服务实现类
 */
@Service
public class LogServiceImpl implements LogService {
    
    @Autowired
    private OperationLogMapper operationLogMapper;
    
    @Override
    public Page<OperationLog> getOperationLogs(Integer pageNum, Integer pageSize,
                                               Integer userId, String operationType,
                                               LocalDateTime startTime, LocalDateTime endTime) {
        Page<OperationLog> page = new Page<>(pageNum, pageSize);
        
        LambdaQueryWrapper<OperationLog> wrapper = new LambdaQueryWrapper<>();
        
        // 添加筛选条件
        if (userId != null) {
            wrapper.eq(OperationLog::getUserId, userId);
        }
        if (operationType != null && !operationType.isEmpty()) {
            wrapper.eq(OperationLog::getOperationType, operationType);
        }
        if (startTime != null && endTime != null) {
            wrapper.between(OperationLog::getOperationTime, startTime, endTime);
        }
        
        // 按时间倒序排列
        wrapper.orderByDesc(OperationLog::getOperationTime);
        
        return operationLogMapper.selectPage(page, wrapper);
    }
    
    @Override
    public Page<OperationLog> getLoginLogs(Integer pageNum, Integer pageSize,
                                          Integer userId, LocalDateTime startTime, LocalDateTime endTime) {
        Page<OperationLog> page = new Page<>(pageNum, pageSize);
        
        LambdaQueryWrapper<OperationLog> wrapper = new LambdaQueryWrapper<>();
        
        // 只查询登录操作
        wrapper.eq(OperationLog::getOperationType, "LOGIN");
        
        // 添加筛选条件
        if (userId != null) {
            wrapper.eq(OperationLog::getUserId, userId);
        }
        if (startTime != null && endTime != null) {
            wrapper.between(OperationLog::getOperationTime, startTime, endTime);
        }
        
        // 按时间倒序排列
        wrapper.orderByDesc(OperationLog::getOperationTime);
        
        return operationLogMapper.selectPage(page, wrapper);
    }
    
    @Override
    public java.util.List<OperationLog> getAllOperationLogs(Integer userId, String operationType, LocalDateTime startTime, LocalDateTime endTime) {
        LambdaQueryWrapper<OperationLog> wrapper = new LambdaQueryWrapper<>();
        if (userId != null) {
            wrapper.eq(OperationLog::getUserId, userId);
        }
        if (operationType != null && !operationType.isEmpty()) {
            wrapper.eq(OperationLog::getOperationType, operationType);
        }
        if (startTime != null && endTime != null) {
            wrapper.between(OperationLog::getOperationTime, startTime, endTime);
        }
        wrapper.orderByDesc(OperationLog::getOperationTime);
        return operationLogMapper.selectList(wrapper);
    }
}
