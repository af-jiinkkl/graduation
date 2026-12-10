package com.example.demo.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serializable;

/**
 * 订单与票档关联表
 */
@Data
@TableName("order_fare")
public class OrderFare implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 主键
     */
    @TableId(type = IdType.INPUT)
    private Integer id;

    /**
     * 票档位ID
     */
    private Integer fareId;

    /**
     * 订单ID
     */
    private Integer orderId;

    /**
     * 购买该票档的数量
     */
    private Integer quantity;
}