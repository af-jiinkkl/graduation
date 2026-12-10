package com.example.demo.service;

/**
 * 库存服务接口
 */
public interface StockService {
    
    /**
     * 初始化库存（MySQL + Redis）
     * @param fareId 票档ID
     * @param totalInventory 总库存数量
     */
    void initializeStock(Integer fareId, Integer totalInventory);
    
    /**
     * 查询剩余库存（优先从 Redis 读取，降级到 MySQL）
     * @param fareId 票档ID
     * @return 剩余库存数量
     */
    Integer getAvailableStock(Integer fareId);
    
    /**
     * 扣减库存（MySQL 行级锁 + Redis 缓存更新）
     * @param fareId 票档ID
     * @param quantity 扣减数量
     * @return 是否扣减成功
     */
    boolean deductStock(Integer fareId, Integer quantity);
    
    /**
     * 恢复库存（MySQL + Redis）
     * @param fareId 票档ID
     * @param quantity 恢复数量
     */
    void restoreStock(Integer fareId, Integer quantity);
    
    /**
     * 从 MySQL 重新加载库存到 Redis
     * @param fareId 票档ID
     */
    void reloadStockFromDB(Integer fareId);
}
