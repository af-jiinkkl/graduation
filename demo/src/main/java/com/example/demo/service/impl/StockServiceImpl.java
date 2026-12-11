package com.example.demo.service.impl;

import com.example.demo.common.ErrorCode;
import com.example.demo.entity.Fare;
import com.example.demo.exception.BusinessException;
import com.example.demo.mapper.FareMapper;
import com.example.demo.service.StockService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import org.springframework.core.io.ClassPathResource;
import org.springframework.data.redis.core.script.DefaultRedisScript;
import org.springframework.scripting.support.ResourceScriptSource;

import javax.annotation.PostConstruct;
import java.util.Collections;
import java.util.concurrent.TimeUnit;

/**
 * 库存服务实现类
 */
@Service
public class StockServiceImpl implements StockService {
    
    private static final Logger logger = LoggerFactory.getLogger(StockServiceImpl.class);
    
    @Autowired
    private FareMapper fareMapper;
    
    @Autowired
    private RedisTemplate<String, Object> redisTemplate;
    
    private static final String STOCK_CACHE_KEY = "stock:fare:";
    private static final long STOCK_CACHE_TTL = 60; // 60分钟
    
    private DefaultRedisScript<Long> deductScript;
    private DefaultRedisScript<Long> restoreScript;
    
    @PostConstruct
    public void init() {
        deductScript = new DefaultRedisScript<>();
        deductScript.setScriptSource(new ResourceScriptSource(new ClassPathResource("lua/stock_deduct.lua")));
        deductScript.setResultType(Long.class);
        
        restoreScript = new DefaultRedisScript<>();
        restoreScript.setScriptSource(new ResourceScriptSource(new ClassPathResource("lua/stock_restore.lua")));
        restoreScript.setResultType(Long.class);
    }
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void initializeStock(Integer fareId, Integer totalInventory) {
        // 验证票档是否存在
        Fare fare = fareMapper.selectById(fareId);
        if (fare == null) {
            throw new BusinessException(ErrorCode.FARE_NOT_FOUND);
        }
        
        // 更新 MySQL 库存
        fare.setTotalInventory(totalInventory);
        fare.setAvailableInventory(totalInventory);
        fare.setLockedInventory(0);
        fare.setSoldQuantity(0);
        fareMapper.updateById(fare);
        
        // 同步到 Redis
        String cacheKey = STOCK_CACHE_KEY + fareId;
        redisTemplate.opsForValue().set(cacheKey, totalInventory, STOCK_CACHE_TTL, TimeUnit.MINUTES);
        
        logger.info("初始化库存成功，票档ID: {}, 总库存: {}", fareId, totalInventory);
    }
    
    @Override
    public Integer getAvailableStock(Integer fareId) {
        // 优先从 Redis 读取
        String cacheKey = STOCK_CACHE_KEY + fareId;
        try {
            Object cachedStock = redisTemplate.opsForValue().get(cacheKey);
            if (cachedStock != null) {
                return (Integer) cachedStock;
            }
        } catch (Exception e) {
            logger.warn("从 Redis 读取库存失败，降级到 MySQL，票档ID: {}", fareId, e);
        }
        
        // Redis 不可用或缓存未命中，从 MySQL 读取
        Fare fare = fareMapper.selectById(fareId);
        if (fare == null) {
            throw new BusinessException(ErrorCode.FARE_NOT_FOUND);
        }
        
        Integer availableStock = fare.getAvailableInventory();
        
        // 尝试回写到 Redis
        try {
            redisTemplate.opsForValue().set(cacheKey, availableStock, STOCK_CACHE_TTL, TimeUnit.MINUTES);
        } catch (Exception e) {
            logger.warn("回写库存到 Redis 失败，票档ID: {}", fareId, e);
        }
        
        return availableStock;
    }
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean deductStock(Integer fareId, Integer quantity) {
        if (quantity <= 0) {
            throw new BusinessException(ErrorCode.INVALID_PARAM);
        }
        
        String cacheKey = STOCK_CACHE_KEY + fareId;
        
        // 1. 执行 Lua 脚本扣减 Redis 库存
        // 返回值：1-成功，0-库存不足，-1-Key不存在
        Long result = redisTemplate.execute(deductScript, Collections.singletonList(cacheKey), quantity);
        
        if (result == null || result == -1) {
            // Redis 中没有缓存，可能是未预热或过期
            // 需要先从 DB 加载到 Redis，再重试
            logger.info("Redis库存不存在，尝试重新加载，票档ID: {}", fareId);
            reloadStockFromDB(fareId);
            result = redisTemplate.execute(deductScript, Collections.singletonList(cacheKey), quantity);
        }
        
        if (result == 0) {
            logger.warn("Redis库存不足，票档ID: {}, 扣减数量: {}", fareId, quantity);
            return false;
        }
        
        // 2. Redis 扣减成功后，再扣减 MySQL（异步或同步）
        // 这里为了数据最终一致性，仍然保留 MySQL 扣减，但因为 Redis 已经挡住了大部分流量，MySQL 压力会小很多
        int affectedRows = fareMapper.deductStock(fareId, quantity);
        
        if (affectedRows == 0) {
            // 极少见的情况：Redis 扣减成功但 MySQL 失败（可能是数据不一致）
            // 需要回滚 Redis 库存
            logger.error("严重错误：Redis扣减成功但MySQL扣减失败（数据不一致），回滚Redis库存。票档ID: {}", fareId);
            restoreRedisStock(fareId, quantity);
            return false;
        }
        
        // 3. 库存变化后清除演唱会详情缓存，避免页面显示旧库存
        evictConcertDetailCache(fareId);

        logger.info("库存扣减成功(Redis+MySQL)，票档ID: {}, 扣减数量: {}", fareId, quantity);
        return true;
    }
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void restoreStock(Integer fareId, Integer quantity) {
        if (quantity <= 0) {
            throw new BusinessException(ErrorCode.INVALID_PARAM);
        }
        
        // 1. 恢复 MySQL 库存
        int affectedRows = fareMapper.restoreStock(fareId, quantity);
        
        if (affectedRows == 0) {
            logger.warn("库存恢复失败，票档ID: {}, 恢复数量: {}", fareId, quantity);
            throw new BusinessException(ErrorCode.FARE_NOT_FOUND);
        }
        
        // 2. 恢复 Redis 库存
        restoreRedisStock(fareId, quantity);

        // 3. 库存变化后清除演唱会详情缓存，避免页面显示旧库存
        evictConcertDetailCache(fareId);

        logger.info("库存恢复成功，票档ID: {}, 恢复数量: {}", fareId, quantity);
    }

    /**
     * 清除演唱会详情缓存
     * <p>fare.venueId 实际存储的是 concertId，详情接口按 concertId 缓存票档库存。</p>
     */
    private void evictConcertDetailCache(Integer fareId) {
        try {
            Fare fare = fareMapper.selectById(fareId);
            if (fare != null && fare.getVenueId() != null) {
                redisTemplate.delete("concert:detail:" + fare.getVenueId());
                logger.info("已清除演唱会详情缓存，票档ID: {}, 演唱会ID: {}", fareId, fare.getVenueId());
            }
        } catch (Exception e) {
            logger.warn("清除演唱会详情缓存失败，票档ID: {}", fareId, e);
        }
    }
    
    // 辅助方法：仅恢复 Redis 库存
    private void restoreRedisStock(Integer fareId, Integer quantity) {
        String cacheKey = STOCK_CACHE_KEY + fareId;
        Long result = redisTemplate.execute(restoreScript, Collections.singletonList(cacheKey), quantity);
        if (result == null || result == -1) {
            // 如果 Redis Key 不存在，重新加载即可
            reloadStockFromDB(fareId);
        }
    }
    
    @Override
    public void reloadStockFromDB(Integer fareId) {
        Fare fare = fareMapper.selectById(fareId);
        if (fare == null) {
            throw new BusinessException(ErrorCode.FARE_NOT_FOUND);
        }
        
        String cacheKey = STOCK_CACHE_KEY + fareId;
        try {
            redisTemplate.opsForValue().set(cacheKey, fare.getAvailableInventory(), STOCK_CACHE_TTL, TimeUnit.MINUTES);
            logger.info("从 MySQL 重新加载库存到 Redis 成功，票档ID: {}, 库存: {}", fareId, fare.getAvailableInventory());
        } catch (Exception e) {
            logger.error("从 MySQL 重新加载库存到 Redis 失败，票档ID: {}", fareId, e);
            throw new BusinessException(ErrorCode.SYSTEM_ERROR);
        }
    }
}
