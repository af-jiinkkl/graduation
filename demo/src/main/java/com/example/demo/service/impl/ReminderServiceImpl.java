package com.example.demo.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.example.demo.entity.Concert;
import com.example.demo.entity.Order;
import com.example.demo.mapper.ConcertMapper;
import com.example.demo.mapper.OrderMapper;
import com.example.demo.service.MessageService;
import com.example.demo.service.ReminderService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.TimeUnit;

/**
 * 演唱会提醒服务实现类
 */
@Service
public class ReminderServiceImpl implements ReminderService {
    
    private static final Logger logger = LoggerFactory.getLogger(ReminderServiceImpl.class);
    
    @Autowired
    private OrderMapper orderMapper;
    
    @Autowired
    private ConcertMapper concertMapper;
    
    @Autowired
    private MessageService messageService;
    
    @Autowired
    private RedisTemplate<String, Object> redisTemplate;
    
    private static final String REMINDER_24H_KEY = "reminder:24h:";
    private static final String REMINDER_2H_KEY = "reminder:2h:";
    
    @Override
    public void createConcertReminder(Integer orderId) {
        try {
            // 查询订单信息
            Order order = orderMapper.selectById(orderId);
            if (order == null) {
                logger.warn("订单不存在，无法创建提醒，订单ID: {}", orderId);
                return;
            }
            
            // TODO: 从订单中获取演唱会信息
            // 由于当前订单表结构限制，暂时无法直接获取演唱会ID和演出时间
            // 这里需要扩展订单表或通过其他方式关联演唱会信息
            
            logger.info("创建演出提醒，订单ID: {}", orderId);
        } catch (Exception e) {
            logger.error("创建演出提醒失败，订单ID: {}", orderId, e);
        }
    }
    
    @Override
    @Scheduled(cron = "0 0 * * * ?") // 每小时执行一次
    public void checkAndSendReminders() {
        try {
            logger.info("开始检查演出提醒");
            
            LocalDateTime now = LocalDateTime.now();
            LocalDateTime after24Hours = now.plusHours(24);
            LocalDateTime after2Hours = now.plusHours(2);
            
            // 查询未来 24 小时内的演唱会
            LambdaQueryWrapper<Concert> wrapper24h = new LambdaQueryWrapper<>();
            wrapper24h.between(Concert::getDate, now, after24Hours)
                     .in(Concert::getStatus, 1, 2); // 1-售票中，2-售罄（均已出票，需要提醒）
            List<Concert> concerts24h = concertMapper.selectList(wrapper24h);
            
            // 发送 24 小时提醒
            for (Concert concert : concerts24h) {
                sendReminder24Hours(concert);
            }
            
            // 查询未来 2 小时内的演唱会
            LambdaQueryWrapper<Concert> wrapper2h = new LambdaQueryWrapper<>();
            wrapper2h.between(Concert::getDate, now, after2Hours)
                    .in(Concert::getStatus, 1, 2);
            List<Concert> concerts2h = concertMapper.selectList(wrapper2h);
            
            // 发送 2 小时提醒
            for (Concert concert : concerts2h) {
                sendReminder2Hours(concert);
            }
            
            logger.info("演出提醒检查完成，24小时提醒: {}, 2小时提醒: {}", 
                concerts24h.size(), concerts2h.size());
        } catch (Exception e) {
            logger.error("检查演出提醒失败", e);
        }
    }
    
    /**
     * 发送 24 小时提醒
     */
    private void sendReminder24Hours(Concert concert) {
        try {
            String redisKey = REMINDER_24H_KEY + concert.getId();
            
            // 检查是否已发送过提醒
            Boolean hasSent = redisTemplate.hasKey(redisKey);
            if (Boolean.TRUE.equals(hasSent)) {
                return;
            }
            
            // 查询购买了该演唱会门票的用户
            List<Integer> userIds = getUserIdsByConcert(concert.getId());
            
            if (userIds.isEmpty()) {
                return;
            }
            
            // 发送提醒消息
            String title = "演出提醒";
            String content = String.format("您购买的演唱会《%s》将在 24 小时后开始，演出时间：%s，请提前安排行程。",
                concert.getName(), concert.getDate());
            
            messageService.sendBatchMessages(userIds, title, content, "CONCERT_REMINDER");
            
            // 标记已发送，设置过期时间为 48 小时
            redisTemplate.opsForValue().set(redisKey, "1", 48, TimeUnit.HOURS);
            
            logger.info("发送 24 小时演出提醒，演唱会ID: {}, 用户数: {}", concert.getId(), userIds.size());
        } catch (Exception e) {
            logger.error("发送 24 小时提醒失败，演唱会ID: {}", concert.getId(), e);
        }
    }
    
    /**
     * 发送 2 小时提醒
     */
    private void sendReminder2Hours(Concert concert) {
        try {
            String redisKey = REMINDER_2H_KEY + concert.getId();
            
            // 检查是否已发送过提醒
            Boolean hasSent = redisTemplate.hasKey(redisKey);
            if (Boolean.TRUE.equals(hasSent)) {
                return;
            }
            
            // 查询购买了该演唱会门票的用户
            List<Integer> userIds = getUserIdsByConcert(concert.getId());
            
            if (userIds.isEmpty()) {
                return;
            }
            
            // 发送提醒消息
            String title = "演出即将开始";
            String content = String.format("您购买的演唱会《%s》将在 2 小时后开始，演出时间：%s，请尽快前往场馆。",
                concert.getName(), concert.getDate());
            
            messageService.sendBatchMessages(userIds, title, content, "CONCERT_REMINDER");
            
            // 标记已发送，设置过期时间为 24 小时
            redisTemplate.opsForValue().set(redisKey, "1", 24, TimeUnit.HOURS);
            
            logger.info("发送 2 小时演出提醒，演唱会ID: {}, 用户数: {}", concert.getId(), userIds.size());
        } catch (Exception e) {
            logger.error("发送 2 小时提醒失败，演唱会ID: {}", concert.getId(), e);
        }
    }
    
    /**
     * 获取购买了指定演唱会门票的用户ID列表
     * 通过 order_user → order → order_fare → fare（fare.venue_id 实际存 concert_id）关联查询
     */
    private List<Integer> getUserIdsByConcert(Integer concertId) {
        List<Integer> userIds = orderMapper.selectUserIdsByConcertId(concertId);
        return userIds != null ? userIds : new ArrayList<>();
    }
}
