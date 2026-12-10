package com.example.demo.service.impl;

import com.alipay.api.AlipayApiException;
import com.alipay.api.AlipayClient;
import com.alipay.api.domain.AlipayTradePagePayModel;
import com.alipay.api.domain.AlipayTradeQueryModel;
import com.alipay.api.internal.util.AlipaySignature;
import com.alipay.api.request.AlipayTradePagePayRequest;
import com.alipay.api.request.AlipayTradeQueryRequest;
import com.alipay.api.response.AlipayTradeQueryResponse;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.example.demo.common.ErrorCode;
import com.example.demo.config.AlipayConfig;
import com.example.demo.entity.Order;
import com.example.demo.entity.OrderUser;
import com.example.demo.entity.Refund;
import com.example.demo.exception.BusinessException;
import com.example.demo.mapper.ConcertMapper;
import com.example.demo.mapper.FareMapper;
import com.example.demo.mapper.OrderMapper;
import com.example.demo.mapper.OrderUserMapper;
import com.example.demo.service.AsyncTicketService;
import com.example.demo.service.ETicketService;
import com.example.demo.service.PaymentService;
import com.example.demo.service.StockService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Map;

/**
 * 支付服务实现类
 */
@Service
public class PaymentServiceImpl implements PaymentService {
    
    private static final Logger logger = LoggerFactory.getLogger(PaymentServiceImpl.class);
    
    @Autowired
    private AlipayClient alipayClient;
    
    @Autowired
    private AlipayConfig alipayConfig;
    
    @Autowired
    private OrderMapper orderMapper;
    
    @Autowired
    private OrderUserMapper orderUserMapper;
    
    @Autowired
    private RedisTemplate<String, Object> redisTemplate;
    
    @Autowired
    private ETicketService eTicketService;

    @Autowired
    private AsyncTicketService asyncTicketService;
    
    private static final String ORDER_TIMEOUT_KEY = "order:timeout:";
    
    @Override
    public String createPayment(Integer orderId, Integer userId) {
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
        
        // 验证订单状态（只有待支付的订单可以支付）
        if (order.getStatus() != 0) {
            throw new BusinessException(ErrorCode.ORDER_ALREADY_PAID);
        }
        
        try {
            // 创建支付请求
            AlipayTradePagePayRequest request = new AlipayTradePagePayRequest();
            request.setNotifyUrl(alipayConfig.getNotifyUrl());
            request.setReturnUrl(alipayConfig.getReturnUrl());
            
            // 设置支付参数
            AlipayTradePagePayModel model = new AlipayTradePagePayModel();
            model.setOutTradeNo(order.getOrderNo());
            model.setTotalAmount(order.getAmount().toString());
            model.setSubject(order.getSubject());
            model.setBody(order.getBody());
            model.setProductCode("FAST_INSTANT_TRADE_PAY");
            
            request.setBizModel(model);
            
            // 调用支付宝 API 生成支付表单
            String form = alipayClient.pageExecute(request).getBody();
            
            logger.info("创建支付成功，订单ID: {}, 订单号: {}", orderId, order.getOrderNo());
            
            return form;
        } catch (AlipayApiException e) {
            logger.error("创建支付失败，订单ID: {}", orderId, e);
            throw new BusinessException(ErrorCode.PAYMENT_FAILED);
        }
    }

    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void handlePaymentCallback(Map<String, String> params) {
        try {
            // 验证签名
            // 证书模式下需要使用 rsaCertCheckV1，但如果是沙箱环境且未配置证书，使用 rsaCheckV1
            boolean signVerified;
            // 简单判断是否配置了证书路径，如果有则用证书验签
            if (isNotBlank(alipayConfig.getAlipayPublicCertPath())) {
                 signVerified = AlipaySignature.rsaCertCheckV1(
                    params,
                    alipayConfig.getAlipayPublicCertPath(),
                    alipayConfig.getCharset(),
                    alipayConfig.getSignType()
                );
            } else {
                // 公钥模式验签
                signVerified = AlipaySignature.rsaCheckV1(
                    params,
                    alipayConfig.getPublicKey(),
                    alipayConfig.getCharset(),
                    alipayConfig.getSignType()
                );
            }
            
            // 验签失败时拒绝处理，防止伪造支付回调
            if (!signVerified) {
                logger.error("支付回调签名验证失败，拒绝处理，参数: {}", params);
                throw new BusinessException(ErrorCode.PAYMENT_SIGNATURE_INVALID);
            }
            
            // 获取回调参数
            String outTradeNo = params.get("out_trade_no"); // 商户订单号
            String tradeNo = params.get("trade_no"); // 支付宝交易号
            String tradeStatus = params.get("trade_status"); // 交易状态
            
            logger.info("收到支付回调，订单号: {}, 支付宝交易号: {}, 交易状态: {}", 
                outTradeNo, tradeNo, tradeStatus);
            
            // 查询订单
            LambdaQueryWrapper<Order> wrapper = new LambdaQueryWrapper<>();
            wrapper.eq(Order::getOrderNo, outTradeNo);
            Order order = orderMapper.selectOne(wrapper);
            
            if (order == null) {
                logger.error("支付回调订单不存在，订单号: {}", outTradeNo);
                return;
            }
            
            // 处理支付成功
            if ("TRADE_SUCCESS".equals(tradeStatus) || "TRADE_FINISHED".equals(tradeStatus)) {
                // 更新订单状态
                if (order.getStatus() == 0) { // 只更新待支付的订单
                    order.setStatus(1); // 1-支付成功
                    order.setUpdateTime(LocalDateTime.now());
                    orderMapper.updateById(order);
                    
                    // 删除 Redis 超时键
                    String timeoutKey = ORDER_TIMEOUT_KEY + order.getId();
                    redisTemplate.delete(timeoutKey);
                    
                    logger.info("订单支付成功，订单ID: {}, 订单号: {}", order.getId(), outTradeNo);
                    
                    // 异步生成电子票
                    asyncTicketService.generateTicketAsync(order.getId());
                }
            }
        } catch (AlipayApiException e) {
            logger.error("处理支付回调失败", e);
            throw new BusinessException(ErrorCode.PAYMENT_FAILED);
        }
    }

    private boolean isNotBlank(String s) {
        return s != null && !s.trim().isEmpty();
    }
    
    /**
     * 向支付宝查询交易是否已支付（用于前端同步回调，防止伪造参数）
     */
    private boolean isTradePaidInAlipay(String outTradeNo) {
        try {
            AlipayTradeQueryRequest request = new AlipayTradeQueryRequest();
            AlipayTradeQueryModel model = new AlipayTradeQueryModel();
            model.setOutTradeNo(outTradeNo);
            request.setBizModel(model);

            AlipayTradeQueryResponse response = alipayClient.execute(request);
            if (response.isSuccess()) {
                String tradeStatus = response.getTradeStatus();
                return "TRADE_SUCCESS".equals(tradeStatus) || "TRADE_FINISHED".equals(tradeStatus);
            }
            logger.warn("查询支付宝交易状态失败，订单号: {}, code: {}, msg: {}",
                outTradeNo, response.getCode(), response.getSubMsg());
        } catch (AlipayApiException e) {
            logger.error("查询支付宝交易状态异常，订单号: {}", outTradeNo, e);
        }
        return false;
    }

    @Autowired
    private StockService stockService;
    
    @Autowired
    private ConcertMapper concertMapper;
    
    @Autowired
    private FareMapper fareMapper;
    
    @Autowired
    private com.example.demo.mapper.OrderFareMapper orderFareMapper;

    @Override
    public Integer getPaymentStatus(Integer orderId) {
        Order order = orderMapper.selectById(orderId);
        if (order == null) {
            throw new BusinessException(ErrorCode.ORDER_NOT_FOUND);
        }
        
        return order.getStatus();
    }
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean refund(Integer orderId, Integer userId, String reason) {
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
        
        // 验证订单状态（只有已支付的订单可以退款）
        if (order.getStatus() != 1) {
            throw new BusinessException(ErrorCode.REFUND_NOT_ALLOWED);
        }
        
        // 验证退票时间（演出前24小时以上）
        java.util.List<com.example.demo.entity.OrderFare> orderFares = orderFareMapper.selectList(
            new LambdaQueryWrapper<com.example.demo.entity.OrderFare>().eq(com.example.demo.entity.OrderFare::getOrderId, order.getId())
        );
        if (!orderFares.isEmpty()) {
            com.example.demo.entity.Fare fare = fareMapper.selectById(orderFares.get(0).getFareId());
            if (fare != null && fare.getVenueId() != null) {
                com.example.demo.entity.Concert concert = concertMapper.selectById(fare.getVenueId());
                if (concert != null && concert.getDate() != null) {
                    LocalDateTime eventTime = concert.getDate();
                    LocalDateTime now = LocalDateTime.now();
                    
                    // 计算距离演出的小时数
                    long hoursUntilEvent = java.time.Duration.between(now, eventTime).toHours();
                    
                    if (hoursUntilEvent < 24) {
                        logger.warn("退款失败，距离演出不足24小时，订单ID: {}, 距离演出: {}小时", orderId, hoursUntilEvent);
                        throw new BusinessException(ErrorCode.REFUND_NOT_ALLOWED);
                    }
                }
            }
        }
        
        try {
            // 调用支付宝退款 API
            // 注意：这里需要使用支付宝的退款接口
            // AlipayTradeRefundRequest request = new AlipayTradeRefundRequest();
            // ... 设置退款参数
            // AlipayTradeRefundResponse response = alipayClient.execute(request);
            
            // 为了简化，这里假设退款成功
            logger.info("调用支付宝退款API，订单号: {}", order.getOrderNo());
            
            // 申请退款（将订单状态改为3-退款中）
            order.setStatus(3); // 3-退款中
            order.setUpdateTime(LocalDateTime.now());
            orderMapper.updateById(order);
            
            // 记录日志，但不恢复库存（等待管理员审核通过后恢复）
            
            logger.info("退款申请提交成功，订单ID: {}, 退款金额: {}", orderId, order.getAmount());
            
            return true;
        } catch (Exception e) {
            logger.error("退款申请失败，订单ID: {}", orderId, e);
            throw new BusinessException(ErrorCode.REFUND_FAILED);
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void syncPaymentStatus(String outTradeNo) {
        if (outTradeNo == null || outTradeNo.trim().isEmpty()) {
            return;
        }
        
        LambdaQueryWrapper<Order> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Order::getOrderNo, outTradeNo);
        Order order = orderMapper.selectOne(wrapper);
        
        if (order == null) {
            logger.warn("前端同步回调订单不存在，订单号: {}", outTradeNo);
            return;
        }
        
        // 只处理待支付的订单
        if (order.getStatus() != 0) {
            logger.info("前端同步回调忽略：订单状态不是待支付，订单ID: {}, 状态: {}", order.getId(), order.getStatus());
            return;
        }

        // 必须向支付宝确认交易确实已支付，避免伪造 out_trade_no 直接改订单状态
        if (!isTradePaidInAlipay(outTradeNo)) {
            logger.warn("前端同步回调忽略：支付宝交易未支付或查询失败，订单号: {}", outTradeNo);
            return;
        }

        order.setStatus(1); // 1-支付成功
        order.setUpdateTime(LocalDateTime.now());
        orderMapper.updateById(order);

        // 删除 Redis 超时键
        String timeoutKey = ORDER_TIMEOUT_KEY + order.getId();
        redisTemplate.delete(timeoutKey);

        logger.info("前端同步回调触发：订单支付成功，订单ID: {}, 订单号: {}", order.getId(), outTradeNo);

        // 异步生成电子票
        asyncTicketService.generateTicketAsync(order.getId());
    }
}
