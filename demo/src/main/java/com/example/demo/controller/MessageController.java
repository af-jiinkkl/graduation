package com.example.demo.controller;

import cn.dev33.satoken.annotation.SaCheckLogin;
import cn.dev33.satoken.stp.StpUtil;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.demo.common.Result;
import com.example.demo.entity.Message;
import com.example.demo.service.MessageService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

/**
 * 消息控制器
 */
@RestController
@RequestMapping("/messages")
public class MessageController {
    
    @Autowired
    private MessageService messageService;
    
    /**
     * 查询用户消息列表
     */
    @GetMapping
    @SaCheckLogin
    public Result<Page<Message>> getUserMessages(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize) {
        Integer userId = StpUtil.getLoginIdAsInt();
        Page<Message> messages = messageService.getUserMessages(userId, pageNum, pageSize);
        return Result.success(messages);
    }
    
    /**
     * 查询消息详情
     */
    @GetMapping("/{messageId}")
    @SaCheckLogin
    public Result<Message> getMessageDetail(@PathVariable Integer messageId) {
        Message message = messageService.getMessageById(messageId);
        return Result.success(message);
    }
    
    /**
     * 标记消息为已读
     */
    @PostMapping("/{messageId}/read")
    @SaCheckLogin
    public Result<Boolean> markAsRead(@PathVariable Integer messageId) {
        Integer userId = StpUtil.getLoginIdAsInt();
        boolean result = messageService.markAsRead(messageId, userId);
        return Result.success(result);
    }
}
