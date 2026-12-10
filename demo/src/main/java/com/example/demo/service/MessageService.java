package com.example.demo.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.demo.entity.Message;

import java.util.List;

/**
 * 消息服务接口
 */
public interface MessageService {
    
    /**
     * 发送系统消息给单个用户
     * 
     * @param userId 用户ID
     * @param title 消息标题
     * @param content 消息内容
     * @param messageType 消息类型
     * @param relatedId 关联业务ID（可选）
     * @return 消息ID
     */
    Integer sendMessage(Integer userId, String title, String content, String messageType, Integer relatedId);
    
    /**
     * 发送系统消息给单个用户（兼容旧接口）
     */
    default Integer sendMessage(Integer userId, String title, String content, String messageType) {
        return sendMessage(userId, title, content, messageType, null);
    }
    
    /**
     * 批量发送消息给多个用户（异步）
     * 
     * @param userIds 用户ID列表
     * @param title 消息标题
     * @param content 消息内容
     * @param messageType 消息类型
     */
    void sendBatchMessages(List<Integer> userIds, String title, String content, String messageType);
    
    /**
     * 查询用户消息列表
     * 
     * @param userId 用户ID
     * @param pageNum 页码
     * @param pageSize 每页大小
     * @return 消息列表
     */
    Page<Message> getUserMessages(Integer userId, Integer pageNum, Integer pageSize);
    
    /**
     * 标记消息为已读
     * 
     * @param messageId 消息记录ID
     * @param userId 用户ID
     * @return 是否成功
     */
    boolean markAsRead(Integer messageId, Integer userId);
    
    /**
     * 查询消息详情
     * 
     * @param messageId 消息ID
     * @return 消息详情
     */
    Message getMessageById(Integer messageId);
}
