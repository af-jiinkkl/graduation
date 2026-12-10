package com.example.demo.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.example.demo.entity.Order;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/**
 * 订单 Mapper
 */
@Mapper
public interface OrderMapper extends BaseMapper<Order> {
    /**
     * 根据演唱会ID查询所有已购票的用户ID
     * 状态说明：1-已支付，6-已核销（核销后订单仍属于有效购票）
     * @param concertId 演唱会ID
     * @return 用户ID列表
     */
    @Select("SELECT DISTINCT ou.user_id " +
            "FROM order_user ou " +
            "JOIN `order` o ON ou.order_id = o.id " +
            "JOIN order_fare of2 ON o.id = of2.order_id " +
            "JOIN fare f ON of2.fare_id = f.id " +
            "WHERE f.venue_id = #{concertId} AND o.status IN (1, 6)")
    List<Integer> selectUserIdsByConcertId(@Param("concertId") Integer concertId);

    /**
     * 查询用户在指定演唱会的有效订单数量（非取消、非退款成功）
     * 有效状态：0-待支付, 1-支付成功, 3-退款中, 5-退款失败, 6-已核销
     */
    @Select("SELECT COUNT(*) " +
            "FROM `order` o " +
            "JOIN order_user ou ON o.id = ou.order_id " +
            "JOIN order_fare of2 ON o.id = of2.order_id " +
            "JOIN fare f ON of2.fare_id = f.id " +
            "WHERE ou.user_id = #{userId} " +
            "AND f.venue_id = #{concertId} " +
            "AND o.status IN (0, 1, 3, 5, 6)")
    int countUserActiveOrdersForConcert(@Param("userId") Integer userId, @Param("concertId") Integer concertId);
}
