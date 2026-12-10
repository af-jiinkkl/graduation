package com.example.demo.service;

/**
 * 支付服务接口
 */
public interface PaymentService {
    
    /**
     * 创建支付
     * @param orderId 订单ID
     * @param userId 用户ID
     * @return 支付URL
     */
    String createPayment(Integer orderId, Integer userId);
    
    /**
     * 处理支付回调
     * @param params 回调参数
     */
    void handlePaymentCallback(java.util.Map<String, String> params);
    
    /**
     * 查询支付状态
     * @param orderId 订单ID
     * @return 支付状态（0-未支付，1-已支付，2-已关闭）
     */
    Integer getPaymentStatus(Integer orderId);
    
    /**
     * 申请退款
     * @param orderId 订单ID
     * @param userId 用户ID
     * @param reason 退款原因
     * @return 退款是否成功
     */
    boolean refund(Integer orderId, Integer userId, String reason);
    /**
     * 同步支付状态
     * @param outTradeNo 订单号
     */
    void syncPaymentStatus(String outTradeNo);
}
