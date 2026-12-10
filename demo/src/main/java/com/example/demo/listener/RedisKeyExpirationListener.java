package com.example.demo.listener;

import com.example.demo.service.OrderService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.connection.Message;
import org.springframework.data.redis.listener.KeyExpirationEventMessageListener;
import org.springframework.data.redis.listener.RedisMessageListenerContainer;
import org.springframework.stereotype.Component;

/**
 * Redis 键过期监听器
 * 监听订单超时键过期事件，自动取消超时订单
 */
@Component
public class RedisKeyExpirationListener extends KeyExpirationEventMessageListener {
    
    private static final Logger logger = LoggerFactory.getLogger(RedisKeyExpirationListener.class);
    
    private static final String ORDER_TIMEOUT_KEY_PREFIX = "order:timeout:";
    
    @Autowired
    private OrderService orderService;
    
    public RedisKeyExpirationListener(RedisMessageListenerContainer listenerContainer) {
        super(listenerContainer);
    }
    
    /**
     * 处理键过期事件
     */
    @Override
    public void onMessage(Message message, byte[] pattern) {
        try {
            // 获取过期的键
            String expiredKey = message.toString();
            
            logger.info("Redis 键过期事件触发，键: {}", expiredKey);
            
            // 判断是否为订单超时键
            if (expiredKey != null && expiredKey.startsWith(ORDER_TIMEOUT_KEY_PREFIX)) {
                // 解析订单ID
                String orderIdStr = expiredKey.substring(ORDER_TIMEOUT_KEY_PREFIX.length());
                try {
                    Integer orderId = Integer.parseInt(orderIdStr);
                    
                    // 调用订单超时处理逻辑
                    orderService.handleOrderTimeout(orderId);
                    
                    logger.info("订单超时处理完成，订单ID: {}", orderId);
                } catch (NumberFormatException e) {
                    logger.error("解析订单ID失败，键: {}", expiredKey, e);
                }
            }
        } catch (Exception e) {
            logger.error("处理 Redis 键过期事件失败", e);
        }
    }
}
