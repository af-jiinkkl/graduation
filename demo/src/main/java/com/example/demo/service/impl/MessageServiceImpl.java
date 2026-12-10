package com.example.demo.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.demo.common.ErrorCode;
import com.example.demo.entity.Message;
import com.example.demo.exception.BusinessException;
import com.example.demo.mapper.MessageMapper;
import com.example.demo.service.MessageService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 消息服务实现类
 */
@Service
public class MessageServiceImpl implements MessageService {
    
    private static final Logger logger = LoggerFactory.getLogger(MessageServiceImpl.class);
    
    @Autowired
    private MessageMapper messageMapper;
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public Integer sendMessage(Integer userId, String title, String content, String messageType, Integer relatedId) {
        try {
            // 创建消息记录
            Message message = new Message();
            message.setTitle(title);
            message.setContent(content);
            message.setMessageType(messageType);
            message.setFromUserId(0); // 系统消息，发送者ID为0
            message.setToUserId(userId); // 设置接收者ID
            message.setReadStatus(0); // 0-未读
            message.setCreateTime(LocalDateTime.now());
            message.setRelatedId(relatedId); // 设置关联ID
            
            messageMapper.insert(message);
            
            logger.info("发送消息成功，消息ID: {}, 接收者ID: {}, 关联ID: {}", message.getId(), userId, relatedId);
            
            return message.getId();
        } catch (Exception e) {
            logger.error("发送消息失败，接收者ID: {}", userId, e);
            return null;
        }
    }
    
    @Override
    @Async("taskExecutor")
    public void sendBatchMessages(List<Integer> userIds, String title, String content, String messageType) {
        try {
            logger.info("开始批量发送消息，接收者数量: {}", userIds.size());
            
            // 批量创建消息记录
            for (Integer userId : userIds) {
                try {
                    Message message = new Message();
                    message.setTitle(title);
                    message.setContent(content);
                    message.setMessageType(messageType);
                    message.setFromUserId(0); // 系统消息
                    message.setToUserId(userId); // 设置接收者ID
                    message.setReadStatus(0); // 0-未读
                    message.setCreateTime(LocalDateTime.now());
                    
                    messageMapper.insert(message);
                } catch (Exception e) {
                    logger.error("发送消息给用户失败，用户ID: {}", userId, e);
                    // 继续发送给其他用户
                }
            }
            
            logger.info("批量发送消息完成，接收者数量: {}", userIds.size());
        } catch (Exception e) {
            logger.error("批量发送消息失败", e);
        }
    }
    
    @Override
    public Page<Message> getUserMessages(Integer userId, Integer pageNum, Integer pageSize) {
        Page<Message> page = new Page<>(pageNum, pageSize);
        
        LambdaQueryWrapper<Message> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Message::getToUserId, userId)
               .orderByDesc(Message::getCreateTime);
        
        return messageMapper.selectPage(page, wrapper);
    }
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean markAsRead(Integer messageId, Integer userId) {
        // 查询消息记录
        Message message = messageMapper.selectById(messageId);
        
        if (message == null) {
            throw new BusinessException(ErrorCode.INVALID_PARAM);
        }
        
        // 验证消息是否属于该用户
        if (!message.getToUserId().equals(userId)) {
            throw new BusinessException(ErrorCode.FORBIDDEN);
        }
        
        // 更新已读状态
        message.setReadStatus(1); // 1-已读
        int result = messageMapper.updateById(message);
        
        logger.info("标记消息已读，消息ID: {}, 用户ID: {}", messageId, userId);
        
        return result > 0;
    }
    
    @Override
    public Message getMessageById(Integer messageId) {
        Message message = messageMapper.selectById(messageId);
        if (message == null) {
            throw new BusinessException(ErrorCode.INVALID_PARAM);
        }
        return message;
    }
}
