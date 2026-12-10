package com.example.demo.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.example.demo.entity.Fare;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Update;

/**
 * 票档 Mapper
 */
@Mapper
public interface FareMapper extends BaseMapper<Fare> {
    
    /**
     * 扣减库存（使用行级锁）
     * @param fareId 票档ID
     * @param quantity 扣减数量
     * @return 影响行数
     */
    @Update("UPDATE fare SET available_inventory = available_inventory - #{quantity}, " +
            "sold_quantity = sold_quantity + #{quantity} " +
            "WHERE id = #{fareId} AND available_inventory >= #{quantity}")
    int deductStock(@Param("fareId") Integer fareId, @Param("quantity") Integer quantity);
    
    /**
     * 恢复库存
     * @param fareId 票档ID
     * @param quantity 恢复数量
     * @return 影响行数
     */
    @Update("UPDATE fare SET available_inventory = available_inventory + #{quantity}, " +
            "sold_quantity = sold_quantity - #{quantity} " +
            "WHERE id = #{fareId}")
    int restoreStock(@Param("fareId") Integer fareId, @Param("quantity") Integer quantity);
}

