package com.example.demo.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.demo.common.ErrorCode;
import com.example.demo.entity.*;
import com.example.demo.exception.BusinessException;
import com.example.demo.mapper.OrderMapper;
import com.example.demo.mapper.OrderUserMapper;
import com.example.demo.mapper.FareMapper;
import com.example.demo.mapper.UserMapper;
import com.example.demo.mapper.OrderFareMapper;
import com.example.demo.service.MessageService;
import com.example.demo.service.OrderService;
import com.example.demo.service.StockService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;
import java.util.concurrent.TimeUnit;

/**
 * 订单服务实现类
 */
@Service
public class OrderServiceImpl implements OrderService {
    
    private static final Logger logger = LoggerFactory.getLogger(OrderServiceImpl.class);
    
    @Autowired
    private OrderMapper orderMapper;
    
    @Autowired
    private OrderUserMapper orderUserMapper;
    
    @Autowired
    private FareMapper fareMapper;
    
    @Autowired
    private UserMapper userMapper;
    
    @Autowired
    private OrderFareMapper orderFareMapper;
    
    @Autowired
    private StockService stockService;
    
    @Autowired
    private RedisTemplate<String, Object> redisTemplate;
    
    private static final String ORDER_TIMEOUT_KEY = "order:timeout:";
    private static final long ORDER_TIMEOUT_MINUTES = 15; // 15分钟超时
    
    @Autowired
    private MessageService messageService;

    @Autowired
    private com.example.demo.mapper.ConcertMapper concertMapper;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Order createOrder(Integer userId, Integer fareId, Integer quantity) {
        // 验证参数
        if (userId == null || fareId == null || quantity == null || quantity <= 0) {
            throw new BusinessException(ErrorCode.INVALID_PARAM);
        }
        
        // 验证用户是否存在
        User user = userMapper.selectById(userId);
        if (user == null) {
            throw new BusinessException(ErrorCode.USER_NOT_FOUND);
        }
        
        // 验证票档是否存在
        Fare fare = fareMapper.selectById(fareId);
        if (fare == null) {
            throw new BusinessException(ErrorCode.FARE_NOT_FOUND);
        }
        
        // 验证票档状态
        if (fare.getStatus() != 1) {
            throw new BusinessException(ErrorCode.FARE_NOT_FOUND);
        }
        
        // 查询对应的演唱会信息以获取演唱会名称
        String concertName = "未知演唱会";
        if (fare.getVenueId() != null) {
            // fare表里的venue_id实际上存的是concert_id
            Concert concert = concertMapper.selectById(fare.getVenueId());
            if (concert != null) {
                concertName = concert.getName();
            }
        }
        
        // 限购检查：每人每场限购1张
        if (quantity > 1) {
            throw new BusinessException(400, "每人每场限购1张门票");
        }
        
        // 检查用户是否已有该演唱会的有效订单（未取消、未退款）
        // 注意：fare.getVenueId() 实际上存储的是 concertId
        int activeOrders = orderMapper.countUserActiveOrdersForConcert(userId, fare.getVenueId());
        if (activeOrders > 0) {
            throw new BusinessException(400, "您已购买过该演唱会门票，无法再次购买");
        }
        
        // 扣减库存（使用行级锁）
        boolean deductSuccess = stockService.deductStock(fareId, quantity);
        if (!deductSuccess) {
            throw new BusinessException(ErrorCode.STOCK_NOT_ENOUGH);
        }
        
        try {
            // 计算订单金额
            BigDecimal amount = fare.getPrice().multiply(new BigDecimal(quantity));
            
            // 生成订单号
            String orderNo = generateOrderNo();
            
            // 创建订单
            Order order = new Order();
            order.setOrderNo(orderNo);
            order.setQuantity(quantity);
            order.setAmount(amount);
            
            // 截断过长的标题，防止超过数据库 varchar(255) 的限制
            String subject = concertName + "-" + fare.getName() + " x " + quantity;
            if (subject.length() > 250) {
                subject = subject.substring(0, 247) + "...";
            }
            order.setSubject(subject);
            
            // 确保 body 不为 null，否则某些数据库配置可能会报错
            order.setBody("演唱会门票订单");
            order.setStatus(0); // 0-待支付
            order.setCreateTime(LocalDateTime.now());
            order.setUpdateTime(LocalDateTime.now());
            
            orderMapper.insert(order);
            
            // 写入 order_fare 关联表
            OrderFare orderFare = new OrderFare();
            orderFare.setOrderId(order.getId());
            orderFare.setFareId(fareId);
            orderFare.setQuantity(quantity);
            // 手动生成一个安全的随机正整数作为ID，避免在没有自增属性的数据库上报错
            // Math.abs 确保生成的 ID 是正数，避免超出数据库 int 范围或引发其他问题
            orderFare.setId(Math.abs((int)(System.currentTimeMillis() % 1000000000) + (int)(Math.random() * 10000)));
            orderFareMapper.insert(orderFare);
            
            // 写入 order_fare 记录之前，需要检查是否有主键ID生成机制，如果是UUID或自增，MyBatis Plus会自动处理
            
            // 创建订单用户关联
            OrderUser orderUser = new OrderUser();
            // 手动生成一个安全的随机正整数作为ID，因为之前截图里看到 order_user 也没有 AUTO_INCREMENT
            orderUser.setId(Math.abs((int)(System.currentTimeMillis() % 1000000000) + (int)(Math.random() * 10000)));
            orderUser.setUserId(userId);
            orderUser.setOrderId(order.getId());
            orderUser.setSnapshotUsername(user.getAccount());
            orderUser.setSnapshotEmail(user.getEmail());
            // 处理手机号为空的情况，防止数据库报错
            orderUser.setSnapshotPhone(user.getMobile() != null ? user.getMobile() : "");
            orderUser.setCreateTime(LocalDateTime.now());
            
            orderUserMapper.insert(orderUser);
            
            // 设置 Redis 超时键（15分钟）
            String timeoutKey = ORDER_TIMEOUT_KEY + order.getId();
            redisTemplate.opsForValue().set(timeoutKey, order.getId(), ORDER_TIMEOUT_MINUTES, TimeUnit.MINUTES);
            
            logger.info("订单创建成功，订单ID: {}, 用户ID: {}, 票档ID: {}, 数量: {}", 
                order.getId(), userId, fareId, quantity);
            
            // 发送下单成功消息
            String msgTitle = "下单成功";
            String msgContent = String.format("您的订单 %s 已创建成功，请在 15 分钟内完成支付，否则订单将自动取消。", order.getOrderNo());
            try {
                messageService.sendMessage(userId, msgTitle, msgContent, "ORDER_CREATE", order.getId());
            } catch (Exception messageException) {
                logger.warn("下单成功消息发送失败，订单ID: {}, 用户ID: {}", order.getId(), userId, messageException);
            }
            
            return order;
        } catch (Exception e) {
            // 订单创建失败，恢复库存
            stockService.restoreStock(fareId, quantity);
            logger.error("订单创建失败，已恢复库存，票档ID: {}, 数量: {}", fareId, quantity, e);
            throw e;
        }
    }

    
    @Override
    public IPage<Order> getUserOrders(Integer userId, Integer page, Integer size, Integer status) {
        Page<Order> pageParam = new Page<>(page, size);
        
        // 查询用户的订单ID列表
        LambdaQueryWrapper<OrderUser> ouWrapper = new LambdaQueryWrapper<>();
        ouWrapper.eq(OrderUser::getUserId, userId);
        java.util.List<OrderUser> orderUsers = orderUserMapper.selectList(ouWrapper);
        
        if (orderUsers.isEmpty()) {
            return pageParam;
        }
        
        // 提取订单ID列表
        java.util.List<Integer> orderIds = orderUsers.stream()
            .map(OrderUser::getOrderId)
            .collect(java.util.stream.Collectors.toList());
        
        // 查询订单列表
        LambdaQueryWrapper<Order> orderWrapper = new LambdaQueryWrapper<>();
        orderWrapper.in(Order::getId, orderIds);
        
        // 按状态筛选
        if (status != null) {
            orderWrapper.eq(Order::getStatus, status);
        }
        
        // 按创建时间倒序
        orderWrapper.orderByDesc(Order::getCreateTime);
        
        return orderMapper.selectPage(pageParam, orderWrapper);
    }
    
    @Override
    public Order getOrderDetail(Integer orderId, Integer userId) {
        // 查询订单
        Order order = orderMapper.selectById(orderId);
        if (order == null) {
            throw new BusinessException(ErrorCode.ORDER_NOT_FOUND);
        }
        
        // 验证订单是否属于该用户
        LambdaQueryWrapper<OrderUser> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(OrderUser::getOrderId, orderId)
               .eq(OrderUser::getUserId, userId);
        OrderUser orderUser = orderUserMapper.selectOne(wrapper);
        
        if (orderUser == null) {
            throw new BusinessException(ErrorCode.FORBIDDEN);
        }
        
        return order;
    }
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void cancelOrder(Integer orderId, Integer userId) {
        // 查询订单
        Order order = orderMapper.selectById(orderId);
        if (order == null) {
            throw new BusinessException(ErrorCode.ORDER_NOT_FOUND);
        }
        
        // 验证订单是否属于该用户
        LambdaQueryWrapper<OrderUser> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(OrderUser::getOrderId, orderId)
               .eq(OrderUser::getUserId, userId);
        OrderUser orderUser = orderUserMapper.selectOne(wrapper);
        
        if (orderUser == null) {
            throw new BusinessException(ErrorCode.FORBIDDEN);
        }
        
        // 验证订单状态（只有待支付的订单可以取消）
        if (order.getStatus() != 0) {
            throw new BusinessException(ErrorCode.ORDER_CANNOT_CANCEL);
        }
        
        // 更新订单状态为已取消
        order.setStatus(2); // 2-支付关闭
        order.setUpdateTime(LocalDateTime.now());
        orderMapper.updateById(order);
        
        // 删除 Redis 超时键
        String timeoutKey = ORDER_TIMEOUT_KEY + orderId;
        redisTemplate.delete(timeoutKey);
        
        // 恢复库存
        LambdaQueryWrapper<OrderFare> fareWrapper = new LambdaQueryWrapper<>();
        fareWrapper.eq(OrderFare::getOrderId, orderId);
        java.util.List<OrderFare> orderFares = orderFareMapper.selectList(fareWrapper);
        
        for (OrderFare orderFare : orderFares) {
            stockService.restoreStock(orderFare.getFareId(), orderFare.getQuantity());
            logger.info("订单取消，库存已恢复，票档ID: {}, 数量: {}", orderFare.getFareId(), orderFare.getQuantity());
        }
        
        logger.info("订单取消成功，订单ID: {}, 用户ID: {}", orderId, userId);
    }
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void handleOrderTimeout(Integer orderId) {
        // 查询订单
        Order order = orderMapper.selectById(orderId);
        if (order == null) {
            logger.warn("订单超时处理失败，订单不存在，订单ID: {}", orderId);
            return;
        }
        
        // 只处理待支付的订单
        if (order.getStatus() != 0) {
            logger.info("订单超时处理跳过，订单状态不是待支付，订单ID: {}, 状态: {}", orderId, order.getStatus());
            return;
        }
        
        // 更新订单状态为已取消
        order.setStatus(2); // 2-支付关闭
        order.setUpdateTime(LocalDateTime.now());
        orderMapper.updateById(order);
        
        // 恢复库存
        LambdaQueryWrapper<OrderFare> fareWrapper = new LambdaQueryWrapper<>();
        fareWrapper.eq(OrderFare::getOrderId, orderId);
        java.util.List<OrderFare> orderFares = orderFareMapper.selectList(fareWrapper);
        
        for (OrderFare orderFare : orderFares) {
            stockService.restoreStock(orderFare.getFareId(), orderFare.getQuantity());
            logger.info("订单超时，库存已恢复，票档ID: {}, 数量: {}", orderFare.getFareId(), orderFare.getQuantity());
        }
        
        logger.info("订单超时自动取消成功，订单ID: {}", orderId);
    }
    
    /**
     * 生成订单号
     */
    private String generateOrderNo() {
        return "ORD" + System.currentTimeMillis() + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
    }
    
    @Override
    public IPage<Order> getAllOrders(Integer page, Integer size, Integer status) {
        Page<Order> pageParam = new Page<>(page, size);
        
        LambdaQueryWrapper<Order> wrapper = new LambdaQueryWrapper<>();
        
        // 按状态筛选
        if (status != null) {
            wrapper.eq(Order::getStatus, status);
        }
        
        // 按创建时间倒序
        wrapper.orderByDesc(Order::getCreateTime);
        
        return orderMapper.selectPage(pageParam, wrapper);
    }
    
    @Override
    public Order getOrderDetailByAdmin(Integer orderId) {
        Order order = orderMapper.selectById(orderId);
        if (order == null) {
            throw new BusinessException(ErrorCode.ORDER_NOT_FOUND);
        }
        return order;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteOrder(Integer orderId) {
        Order order = orderMapper.selectById(orderId);
        if (order == null) {
            throw new BusinessException(ErrorCode.ORDER_NOT_FOUND);
        }
        
        // 1. 删除订单关联的用户关系
        orderUserMapper.delete(new LambdaQueryWrapper<OrderUser>().eq(OrderUser::getOrderId, orderId));
        
        // 2. 删除订单关联的票档记录
        orderFareMapper.delete(new LambdaQueryWrapper<OrderFare>().eq(OrderFare::getOrderId, orderId));
        
        // 3. 删除订单本身
        orderMapper.deleteById(orderId);
    }
    
    @Override
    public java.util.List<Order> getAllOrdersForExport() {
        return orderMapper.selectList(new LambdaQueryWrapper<Order>().orderByDesc(Order::getCreateTime));
    }
}
