package com.example.demo.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.example.demo.entity.Concert;
import com.example.demo.entity.Fare;
import com.example.demo.entity.Order;
import com.example.demo.entity.OrderUser;
import com.example.demo.entity.User;
import com.example.demo.mapper.ConcertMapper;
import com.example.demo.mapper.FareMapper;
import com.example.demo.mapper.OrderMapper;
import com.example.demo.mapper.OrderUserMapper;
import com.example.demo.mapper.UserMapper;
import com.example.demo.service.StatisticsService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 统计服务实现类
 */
@Service
public class StatisticsServiceImpl implements StatisticsService {
    
    private static final Logger logger = LoggerFactory.getLogger(StatisticsServiceImpl.class);
    
    @Autowired
    private OrderMapper orderMapper;
    
    @Autowired
    private UserMapper userMapper;
    
    @Autowired
    private ConcertMapper concertMapper;
    
    @Autowired
    private FareMapper fareMapper;

    @Autowired
    private com.example.demo.mapper.VenueMapper venueMapper;
    
    @Autowired
    private com.example.demo.mapper.ArtistMapper artistMapper;

    @Autowired
    private OrderUserMapper orderUserMapper;
    
    @Override
    public Map<String, Object> getOrderStatistics(LocalDateTime startTime, LocalDateTime endTime) {
        Map<String, Object> result = new HashMap<>();
        
        try {
            // 查询时间范围内的所有订单
            LambdaQueryWrapper<Order> wrapper = new LambdaQueryWrapper<>();
            wrapper.between(Order::getCreateTime, startTime, endTime);
            List<Order> orders = orderMapper.selectList(wrapper);
            
            // 统计各状态订单数量
            long totalOrders = orders.size();
            // 已支付/已核销都算有效订单；3-退款中, 4-已退款, 5-退款失败计入退款
            long paidOrders = orders.stream().filter(o -> o.getStatus() == 1 || o.getStatus() == 6).count();
            long cancelledOrders = orders.stream().filter(o -> o.getStatus() == 2).count();
            long refundedOrders = orders.stream().filter(o -> o.getStatus() == 3 || o.getStatus() == 4 || o.getStatus() == 5).count();
            
            result.put("totalOrders", totalOrders);
            result.put("paidOrders", paidOrders);
            result.put("cancelledOrders", cancelledOrders);
            result.put("refundedOrders", refundedOrders);
            result.put("pendingOrders", totalOrders - paidOrders - cancelledOrders - refundedOrders);
            
            logger.info("订单统计完成，时间范围: {} - {}, 总订单数: {}", startTime, endTime, totalOrders);
        } catch (Exception e) {
            logger.error("订单统计失败", e);
        }
        
        return result;
    }

    @Override
    public Map<String, Object> getOverviewStatistics() {
        Map<String, Object> result = new HashMap<>();
        
        try {
            // 1. 基础数量统计
            long venues = venueMapper.selectCount(null);
            long artists = artistMapper.selectCount(null);
            long concerts = concertMapper.selectCount(null);
            long orders = orderMapper.selectCount(null);
            long users = userMapper.selectCount(null);
            
            // 2. 待处理退款（状态为3-退款中的订单）
            LambdaQueryWrapper<Order> refundWrapper = new LambdaQueryWrapper<>();
            refundWrapper.eq(Order::getStatus, 3); // 3-退款中
            long refunds = orderMapper.selectCount(refundWrapper);
            
            // 3. 总收入（已支付订单总额，状态为1-已支付或4-已退款(如果是部分退款)）
            // 注意：如果已退款订单不计入收入，则只统计状态1
            // 这里假设只要支付过的都算历史收入，或者只算净收入
            // 简单起见，只统计当前状态为1的
            LambdaQueryWrapper<Order> paidOrderWrapper = new LambdaQueryWrapper<>();
            paidOrderWrapper.in(Order::getStatus, 1, 6); // 1-已支付，6-已核销
            List<Order> paidOrders = orderMapper.selectList(paidOrderWrapper);
            BigDecimal revenue = paidOrders.stream()
                .map(Order::getAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
                
            // 4. 今日订单数
            LocalDateTime todayStart = LocalDateTime.now().withHour(0).withMinute(0).withSecond(0).withNano(0);
            LocalDateTime todayEnd = LocalDateTime.now().withHour(23).withMinute(59).withSecond(59).withNano(999999999);
            LambdaQueryWrapper<Order> todayOrderWrapper = new LambdaQueryWrapper<>();
            todayOrderWrapper.between(Order::getCreateTime, todayStart, todayEnd);
            long todayOrders = orderMapper.selectCount(todayOrderWrapper);
            
            result.put("venues", venues);
            result.put("artists", artists);
            result.put("concerts", concerts);
            result.put("orders", orders);
            result.put("users", users);
            result.put("refunds", refunds);
            result.put("revenue", revenue);
            result.put("todayOrders", todayOrders);
            
            logger.info("首页总览统计完成");
        } catch (Exception e) {
            logger.error("获取总览统计失败", e);
        }
        
        return result;
    }
    
    @Override
    public Map<String, Object> getSalesStatistics(LocalDateTime startTime, LocalDateTime endTime, String groupBy) {
        Map<String, Object> result = new HashMap<>();
        
        try {
            // 查询时间范围内已支付的订单
            LambdaQueryWrapper<Order> wrapper = new LambdaQueryWrapper<>();
            wrapper.between(Order::getCreateTime, startTime, endTime)
                   .in(Order::getStatus, 1, 6); // 1-已支付，6-已核销
            List<Order> paidOrders = orderMapper.selectList(wrapper);
            
            // 计算总销售额
            BigDecimal totalSales = paidOrders.stream()
                .map(Order::getAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
            
            result.put("totalSales", totalSales);
            result.put("orderCount", paidOrders.size());
            result.put("averageOrderAmount", paidOrders.isEmpty() ? BigDecimal.ZERO : 
                totalSales.divide(BigDecimal.valueOf(paidOrders.size()), 2, BigDecimal.ROUND_HALF_UP));
            
            // TODO: 实现按日、周、月分组统计
            // 这需要更复杂的 SQL 查询或数据处理逻辑
            
            logger.info("销售额统计完成，时间范围: {} - {}, 总销售额: {}", startTime, endTime, totalSales);
        } catch (Exception e) {
            logger.error("销售额统计失败", e);
        }
        
        return result;
    }
    
    @Override
    public Map<String, Object> getConcertSalesStatistics(Integer concertId) {
        Map<String, Object> result = new HashMap<>();
        
        try {
            // 查询演唱会信息
            Concert concert = concertMapper.selectById(concertId);
            if (concert == null) {
                return result;
            }
            
            // 查询该演唱会的所有票档
            LambdaQueryWrapper<Fare> fareWrapper = new LambdaQueryWrapper<>();
            fareWrapper.eq(Fare::getVenueId, concertId);
            List<Fare> fares = fareMapper.selectList(fareWrapper);
            
            // 统计总票数和剩余票数
            int totalTickets = fares.stream().mapToInt(Fare::getTotalInventory).sum();
            int availableTickets = fares.stream().mapToInt(Fare::getAvailableInventory).sum();
            int soldTickets = totalTickets - availableTickets;
            
            // 计算售票率
            double salesRate = totalTickets > 0 ? (double) soldTickets / totalTickets * 100 : 0;
            
            result.put("concertId", concertId);
            result.put("concertName", concert.getName());
            result.put("totalTickets", totalTickets);
            result.put("soldTickets", soldTickets);
            result.put("availableTickets", availableTickets);
            result.put("salesRate", String.format("%.2f%%", salesRate));
            
            logger.info("演唱会销售统计完成，演唱会ID: {}, 售票率: {}", concertId, salesRate);
        } catch (Exception e) {
            logger.error("演唱会销售统计失败，演唱会ID: {}", concertId, e);
        }
        
        return result;
    }
    
    @Override
    public Map<String, Object> getUserStatistics(LocalDateTime startTime, LocalDateTime endTime) {
        Map<String, Object> result = new HashMap<>();
        
        try {
            // 查询时间范围内新增的用户
            LambdaQueryWrapper<User> newUserWrapper = new LambdaQueryWrapper<>();
            newUserWrapper.between(User::getCreateTime, startTime, endTime);
            long newUsers = userMapper.selectCount(newUserWrapper);
            
            // 查询时间范围内有订单的用户（活跃用户）
            LambdaQueryWrapper<Order> orderWrapper = new LambdaQueryWrapper<>();
            orderWrapper.between(Order::getCreateTime, startTime, endTime);
            List<Order> orders = orderMapper.selectList(orderWrapper);
            
            // 通过 OrderUser 关联表统计活跃用户数（去重）
            long activeUsers = 0;
            if (!orders.isEmpty()) {
                List<Integer> orderIds = orders.stream().map(Order::getId).collect(java.util.stream.Collectors.toList());
                LambdaQueryWrapper<OrderUser> orderUserWrapper = new LambdaQueryWrapper<>();
                orderUserWrapper.in(OrderUser::getOrderId, orderIds);
                List<OrderUser> orderUsers = orderUserMapper.selectList(orderUserWrapper);
                activeUsers = orderUsers.stream()
                    .map(OrderUser::getUserId)
                    .distinct()
                    .count();
            }
            
            result.put("newUsers", newUsers);
            result.put("activeUsers", activeUsers);
            result.put("startTime", startTime);
            result.put("endTime", endTime);
            
            logger.info("用户统计完成，时间范围: {} - {}, 新增用户: {}, 活跃用户: {}", 
                startTime, endTime, newUsers, activeUsers);
        } catch (Exception e) {
            logger.error("用户统计失败", e);
        }
        
        return result;
    }
    
    @Override
    public Map<String, Object> getHotConcerts(Integer limit) {
        Map<String, Object> result = new HashMap<>();
        
        try {
            // 查询所有演唱会
            List<Concert> concerts = concertMapper.selectList(null);
            
            // 计算每个演唱会的销售情况
            List<Map<String, Object>> hotConcerts = new ArrayList<>();
            
            for (Concert concert : concerts) {
                LambdaQueryWrapper<Fare> fareWrapper = new LambdaQueryWrapper<>();
                fareWrapper.eq(Fare::getVenueId, concert.getId());
                List<Fare> fares = fareMapper.selectList(fareWrapper);
                
                int totalTickets = fares.stream().mapToInt(Fare::getTotalInventory).sum();
                int soldTickets = totalTickets - fares.stream().mapToInt(Fare::getAvailableInventory).sum();
                
                if (soldTickets > 0) {
                    Map<String, Object> concertData = new HashMap<>();
                    concertData.put("concertId", concert.getId());
                    concertData.put("concertName", concert.getName());
                    concertData.put("soldTickets", soldTickets);
                    concertData.put("totalTickets", totalTickets);
                    concertData.put("salesRate", totalTickets > 0 ? (double) soldTickets / totalTickets * 100 : 0);
                    concertData.put("date", concert.getDate());
                    
                    hotConcerts.add(concertData);
                }
            }
            
            // 按销售票数排序
            hotConcerts.sort((a, b) -> 
                Integer.compare((Integer) b.get("soldTickets"), (Integer) a.get("soldTickets")));
            
            // 限制返回数量
            if (limit != null && limit > 0 && hotConcerts.size() > limit) {
                hotConcerts = hotConcerts.subList(0, limit);
            }
            
            result.put("hotConcerts", hotConcerts);
            result.put("total", hotConcerts.size());
            
            logger.info("热门演唱会排行榜查询完成，返回数量: {}", hotConcerts.size());
        } catch (Exception e) {
            logger.error("热门演唱会排行榜查询失败", e);
        }
        
        return result;
    }
}
