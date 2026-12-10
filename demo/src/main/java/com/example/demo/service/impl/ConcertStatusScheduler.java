package com.example.demo.service.impl;

import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.example.demo.entity.Concert;
import com.example.demo.mapper.ConcertMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

/**
 * 演唱会状态定时更新服务
 * 自动更新演唱会状态：待售票 -> 售票中 -> 演出结束
 */
@Service
public class ConcertStatusScheduler {
    
    private static final Logger logger = LoggerFactory.getLogger(ConcertStatusScheduler.class);
    
    @Autowired
    private ConcertMapper concertMapper;
    
    /**
     * 每分钟检查并更新演唱会状态
     * 状态说明：
     * 0 - 待售票
     * 1 - 售票中
     * 2 - 票已售罄
     * 3 - 演出结束
     * 4 - 已取消
     */
    @Scheduled(cron = "0 * * * * ?") // 每分钟执行一次
    public void updateConcertStatus() {
        try {
            LocalDateTime now = LocalDateTime.now();
            
            // 1. 将到达售票开始时间的"待售票"演唱会更新为"售票中"
            LambdaUpdateWrapper<Concert> startSaleWrapper = new LambdaUpdateWrapper<>();
            startSaleWrapper.eq(Concert::getStatus, 0) // 待售票
                    .le(Concert::getSaleStartTime, now) // 售票开始时间 <= 当前时间
                    .gt(Concert::getSaleEndTime, now) // 售票结束时间 > 当前时间
                    .set(Concert::getStatus, 1) // 更新为售票中
                    .set(Concert::getUpdateTime, now);
            
            int startSaleCount = concertMapper.update(null, startSaleWrapper);
            if (startSaleCount > 0) {
                logger.info("自动更新 {} 场演唱会状态：待售票 -> 售票中", startSaleCount);
            }
            
            // 2. 将售票结束时间已过的"售票中"演唱会更新为"待售票"（如果演出时间未到）
            // 注意：这里假设售票结束后到演出开始前，状态应该保持为"售票中"或根据业务需求调整
            
            // 3. 将演出时间已过的演唱会更新为"演出结束"
            LambdaUpdateWrapper<Concert> endConcertWrapper = new LambdaUpdateWrapper<>();
            endConcertWrapper.in(Concert::getStatus, 0, 1, 2) // 待售票、售票中、票已售罄
                    .lt(Concert::getDate, now) // 演出时间 < 当前时间
                    .set(Concert::getStatus, 3) // 更新为演出结束
                    .set(Concert::getUpdateTime, now);
            
            int endConcertCount = concertMapper.update(null, endConcertWrapper);
            if (endConcertCount > 0) {
                logger.info("自动更新 {} 场演唱会状态：-> 演出结束", endConcertCount);
            }
            
        } catch (Exception e) {
            logger.error("更新演唱会状态失败", e);
        }
    }
}
