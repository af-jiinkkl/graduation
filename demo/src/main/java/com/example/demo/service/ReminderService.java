package com.example.demo.service;

/**
 * 演唱会提醒服务接口
 */
public interface ReminderService {
    
    /**
     * 创建演出提醒（在订单支付成功后调用）
     * 
     * @param orderId 订单ID
     */
    void createConcertReminder(Integer orderId);
    
    /**
     * 检查并发送演出提醒（定时任务调用）
     * 在演出前 24 小时和 2 小时发送提醒
     */
    void checkAndSendReminders();
}
