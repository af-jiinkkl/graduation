package com.example.demo.service.impl;

import com.alipay.api.AlipayApiException;
import com.alipay.api.AlipayClient;
import com.alipay.api.domain.AlipayTradeRefundModel;
import com.alipay.api.request.AlipayTradeRefundRequest;
import com.alipay.api.response.AlipayTradeRefundResponse;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.demo.common.ErrorCode;
import com.example.demo.entity.*;
import com.example.demo.exception.BusinessException;
import com.example.demo.mapper.*;
import com.example.demo.service.RefundService;
import com.example.demo.service.StockService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * 退款服务实现类
 */
@Service
public class RefundServiceImpl implements RefundService {

    private static final Logger logger = LoggerFactory.getLogger(RefundServiceImpl.class);

    @Autowired
    private AlipayClient alipayClient;

    @Autowired
    private StockService stockService;

    @Autowired
    private OrderMapper orderMapper;
    
    @Autowired
    private OrderUserMapper orderUserMapper;
    
    @Autowired
    private UserMapper userMapper;
    
    @Autowired
    private FareMapper fareMapper;
    
    @Autowired
    private ConcertMapper concertMapper;
    
    @Autowired
    private OrderFareMapper orderFareMapper;
    
    @Autowired
    private com.example.demo.service.MessageService messageService;
    
    @Override
    public IPage<RefundDetail> getAllRefunds(Integer page, Integer size, Integer status) {
        Page<Order> pageParam = new Page<>(page, size);
        LambdaQueryWrapper<Order> queryWrapper = new LambdaQueryWrapper<>();
        
        // 状态说明：3-退款中, 4-已退款, 5-退款失败/拒绝
        if (status != null) {
            queryWrapper.eq(Order::getStatus, status);
        } else {
            // 默认查询所有退款相关的订单
            queryWrapper.in(Order::getStatus, Arrays.asList(3, 4, 5));
        }
        
        queryWrapper.orderByDesc(Order::getUpdateTime);
        
        IPage<Order> orderPage = orderMapper.selectPage(pageParam, queryWrapper);
        
        // 转换为 RefundDetail
        Page<RefundDetail> detailPage = new Page<>(page, size);
        detailPage.setTotal(orderPage.getTotal());
        
        List<RefundDetail> details = new ArrayList<>();
        for (Order order : orderPage.getRecords()) {
            RefundDetail detail = buildRefundDetailFromOrder(order);
            details.add(detail);
        }
        detailPage.setRecords(details);
        
        return detailPage;
    }
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void approveRefund(Integer orderId, String remark) {
        Order order = orderMapper.selectById(orderId);
        if (order == null) {
            throw new BusinessException(ErrorCode.ORDER_NOT_FOUND);
        }
        
        // 只有退款中状态才能同意
        if (order.getStatus() != 3) {
            throw new BusinessException(ErrorCode.REFUND_STATUS_ERROR);
        }

        // 1. 调用支付宝退款接口，成功后才修改订单状态（失败则保持"退款中"）
        try {
            AlipayTradeRefundRequest refundRequest = new AlipayTradeRefundRequest();
            AlipayTradeRefundModel refundModel = new AlipayTradeRefundModel();
            refundModel.setOutTradeNo(order.getOrderNo());
            refundModel.setRefundAmount(order.getAmount().toPlainString());
            refundModel.setRefundReason(remark != null && !remark.trim().isEmpty() ? remark : "用户申请退款");
            refundRequest.setBizModel(refundModel);

            AlipayTradeRefundResponse refundResponse = alipayClient.execute(refundRequest);
            if (!refundResponse.isSuccess()) {
                String message = refundResponse.getSubMsg() != null ? refundResponse.getSubMsg() : refundResponse.getMsg();
                logger.error("支付宝退款失败，订单号: {}, code: {}, msg: {}", order.getOrderNo(), refundResponse.getCode(), message);
                throw new BusinessException(ErrorCode.REFUND_FAILED.getCode(), "支付宝退款失败: " + message);
            }
            logger.info("支付宝退款成功，订单号: {}, 退款金额: {}", order.getOrderNo(), order.getAmount());
        } catch (AlipayApiException e) {
            logger.error("调用支付宝退款接口异常，订单号: {}", order.getOrderNo(), e);
            throw new BusinessException(ErrorCode.REFUND_FAILED);
        }

        // 2. 更新订单状态为已退款
        order.setStatus(4); // 4-已退款
        order.setUpdateTime(LocalDateTime.now());
        orderMapper.updateById(order);

        // 3. 恢复库存（同时恢复 Redis 缓存与 MySQL，避免库存不一致）
        List<OrderFare> orderFares = orderFareMapper.selectList(
            new LambdaQueryWrapper<OrderFare>().eq(OrderFare::getOrderId, orderId)
        );
        for (OrderFare orderFare : orderFares) {
            stockService.restoreStock(orderFare.getFareId(), orderFare.getQuantity());
        }
        
        // 发送退款成功消息
        OrderUser orderUser = orderUserMapper.selectOne(
            new LambdaQueryWrapper<OrderUser>().eq(OrderUser::getOrderId, orderId)
        );
        if (orderUser != null) {
            String msgTitle = "退款申请已通过";
            String msgContent = String.format("您的订单 %s 退款申请已审核通过，款项将原路退回。", order.getOrderNo());
            messageService.sendMessage(orderUser.getUserId(), msgTitle, msgContent, "REFUND_SUCCESS", orderId);
        }
    }
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void rejectRefund(Integer orderId, String remark) {
        Order order = orderMapper.selectById(orderId);
        if (order == null) {
            throw new BusinessException(ErrorCode.ORDER_NOT_FOUND);
        }
        
        // 只有退款中状态才能拒绝
        if (order.getStatus() != 3) {
            throw new BusinessException(ErrorCode.REFUND_STATUS_ERROR);
        }
        
        // 更新订单状态为退款失败/拒绝
        order.setStatus(5); // 5-退款失败/拒绝
        order.setUpdateTime(LocalDateTime.now());
        orderMapper.updateById(order);
        
        // 拒绝退款，无需操作库存
        
        // 发送退款拒绝消息
        OrderUser orderUser = orderUserMapper.selectOne(
            new LambdaQueryWrapper<OrderUser>().eq(OrderUser::getOrderId, orderId)
        );
        if (orderUser != null) {
            String msgTitle = "退款申请已拒绝";
            String msgContent = String.format("您的订单 %s 退款申请已被拒绝。原因：%s", order.getOrderNo(), remark != null ? remark : "不符合退款条件");
            messageService.sendMessage(orderUser.getUserId(), msgTitle, msgContent, "REFUND_FAILED", orderId);
        }
    }
    
    @Override
    public RefundDetail getRefundDetail(Integer orderId) {
        Order order = orderMapper.selectById(orderId);
        if (order == null) {
            throw new BusinessException(ErrorCode.ORDER_NOT_FOUND);
        }
        
        // 只有退款相关状态才能查询详情
        if (order.getStatus() != 3 && order.getStatus() != 4 && order.getStatus() != 5) {
            throw new BusinessException(ErrorCode.REFUND_NOT_FOUND);
        }
        
        return buildRefundDetailFromOrder(order);
    }
    
    @Override
    public List<com.example.demo.dto.RefundExportDto> getAllRefundsForExport() {
        // 查询所有退款相关的订单
        LambdaQueryWrapper<Order> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.in(Order::getStatus, Arrays.asList(3, 4, 5));
        queryWrapper.orderByDesc(Order::getUpdateTime);
        List<Order> orders = orderMapper.selectList(queryWrapper);
        
        List<com.example.demo.dto.RefundExportDto> exportList = new ArrayList<>();
        for (Order order : orders) {
            RefundDetail detail = buildRefundDetailFromOrder(order);
            com.example.demo.dto.RefundExportDto dto = new com.example.demo.dto.RefundExportDto();
            dto.setId(detail.getRefund().getId());
            dto.setOrderNo(detail.getOrder() != null ? detail.getOrder().getOrderNo() : "");
            dto.setConcertName(detail.getConcert() != null ? detail.getConcert().getName() : "");
            dto.setUserAccount(detail.getUser() != null ? detail.getUser().getAccount() : "");
            dto.setAmount(detail.getRefund().getAmount());
            dto.setReason(detail.getRefund().getReason());
            
            // 状态转换
            String statusText = "未知";
            switch (detail.getRefund().getStatus()) {
                case 0: statusText = "待审核"; break;
                case 1: statusText = "已同意"; break;
                case 2: statusText = "已拒绝"; break;
            }
            dto.setStatusText(statusText);
            
            dto.setCreateTime(detail.getRefund().getCreateTime());
            dto.setUpdateTime(detail.getRefund().getUpdateTime());
            dto.setRemark(detail.getRefund().getRemark());
            
            exportList.add(dto);
        }
        return exportList;
    }
    
    /**
     * 从订单构建退款详情对象
     */
    private RefundDetail buildRefundDetailFromOrder(Order order) {
        RefundDetail detail = new RefundDetail();
        
        // 构造虚拟的 Refund 对象以兼容前端显示
        Refund refund = new Refund();
        refund.setId(order.getId()); // 使用订单ID作为退款ID
        refund.setOrderId(order.getId());
        refund.setAmount(order.getAmount());
        refund.setReason("用户申请退款"); // 简化处理，实际原因可能需要从日志或其他地方获取
        
        // 映射状态
        int refundStatus = 0; // 默认待审核
        if (order.getStatus() == 4) refundStatus = 1; // 已同意
        else if (order.getStatus() == 5) refundStatus = 2; // 已拒绝
        refund.setStatus(refundStatus);
        
        refund.setCreateTime(order.getUpdateTime()); // 使用订单最后更新时间作为退款相关时间
        detail.setRefund(refund);
        
        detail.setOrder(order);
        
        // 查询用户信息
        OrderUser orderUser = orderUserMapper.selectOne(
            new QueryWrapper<OrderUser>().eq("order_id", order.getId())
        );
        if (orderUser != null) {
            User user = userMapper.selectById(orderUser.getUserId());
            detail.setUser(user);
        }
        
        // 查询演唱会信息
        List<OrderFare> orderFares = orderFareMapper.selectList(
            new LambdaQueryWrapper<OrderFare>().eq(OrderFare::getOrderId, order.getId())
        );
        if (!orderFares.isEmpty()) {
            OrderFare firstOrderFare = orderFares.get(0);
            Fare fare = fareMapper.selectById(firstOrderFare.getFareId());
            if (fare != null && fare.getVenueId() != null) {
                Concert concert = concertMapper.selectById(fare.getVenueId());
                detail.setConcert(concert);
            }
            detail.setFareName(fare != null ? fare.getName() : "");
            detail.setQuantity(firstOrderFare.getQuantity());
        }
        return detail;
    }
}
