package com.example.demo.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.demo.entity.OperationLog;

import java.time.LocalDateTime;

/**
 * 日志服务接口
 */
public interface LogService {
    
    /**
     * 查询操作日志（支持分页和筛选）
     * 
     * @param pageNum 页码
     * @param pageSize 每页大小
     * @param userId 用户ID（可选）
     * @param operationType 操作类型（可选）
     * @param startTime 开始时间（可选）
     * @param endTime 结束时间（可选）
     * @return 操作日志分页列表
     */
    Page<OperationLog> getOperationLogs(Integer pageNum, Integer pageSize, 
                                        Integer userId, String operationType,
                                        LocalDateTime startTime, LocalDateTime endTime);
    
    /**
     * 查询登录日志
     * 
     * @param pageNum 页码
     * @param pageSize 每页大小
     * @param userId 用户ID（可选）
     * @param startTime 开始时间（可选）
     * @param endTime 结束时间（可选）
     * @return 登录日志分页列表
     */
    Page<OperationLog> getLoginLogs(Integer pageNum, Integer pageSize,
                                    Integer userId, LocalDateTime startTime, LocalDateTime endTime);
    
    /**
     * 获取所有操作日志（用于导出）
     */
    java.util.List<OperationLog> getAllOperationLogs(Integer userId, String operationType, LocalDateTime startTime, LocalDateTime endTime);
}
