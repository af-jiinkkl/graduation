package com.example.demo.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.example.demo.entity.OrderUser;
import org.apache.ibatis.annotations.Mapper;

/**
 * 订单用户关联 Mapper
 */
@Mapper
public interface OrderUserMapper extends BaseMapper<OrderUser> {
}
