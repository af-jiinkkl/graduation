package com.example.demo.common;

/**
 * 错误码枚举
 */
public enum ErrorCode {
    
    // 通用错误码
    SUCCESS(200, "操作成功"),
    BAD_REQUEST(400, "请求参数错误"),
    UNAUTHORIZED(401, "未授权"),
    FORBIDDEN(403, "无权限"),
    NOT_FOUND(404, "资源不存在"),
    CONFLICT(409, "资源冲突"),
    SYSTEM_ERROR(500, "系统内部错误"),
    
    // 用户相关 (1xxx)
    USER_NOT_FOUND(1001, "用户不存在"),
    USER_ALREADY_EXISTS(1002, "用户已存在"),
    INVALID_CREDENTIALS(1003, "用户名或密码错误"),
    USER_DISABLED(1004, "用户已被禁用"),
    PASSWORD_ERROR(1005, "密码错误"),
    OLD_PASSWORD_ERROR(1006, "旧密码错误"),
    MOBILE_ALREADY_EXISTS(1007, "手机号已存在"),
    EMAIL_ALREADY_EXISTS(1008, "邮箱已存在"),
    
    // 演唱会相关 (2xxx)
    CONCERT_NOT_FOUND(2001, "演唱会不存在"),
    CONCERT_ALREADY_STARTED(2002, "演唱会已开始"),
    CONCERT_CANCELLED(2003, "演唱会已取消"),
    
    // 订单相关 (3xxx)
    ORDER_NOT_FOUND(3001, "订单不存在"),
    ORDER_EXPIRED(3002, "订单已过期"),
    ORDER_ALREADY_PAID(3003, "订单已支付"),
    ORDER_CANNOT_CANCEL(3004, "订单不可取消"),
    ORDER_STATUS_INVALID(3005, "订单状态无效"),
    ORDER_STATUS_ERROR(3006, "订单状态错误"),
    
    // 库存相关 (4xxx)
    STOCK_NOT_ENOUGH(4001, "库存不足"),
    STOCK_LOCKED(4002, "库存已锁定"),
    STOCK_DEDUCT_FAILED(4003, "库存扣减失败"),
    
    // 支付相关 (5xxx)
    PAYMENT_FAILED(5001, "支付失败"),
    PAYMENT_NOT_FOUND(5002, "支付记录不存在"),
    REFUND_FAILED(5003, "退款失败"),
    REFUND_NOT_ALLOWED(5004, "不允许退款（演出前24小时内或订单状态不符）"),
    PAYMENT_SIGNATURE_INVALID(5005, "支付签名验证失败"),
    REFUND_NOT_FOUND(5006, "退款记录不存在"),
    REFUND_STATUS_ERROR(5007, "退款状态错误"),
    
    // 电子票相关 (6xxx)
    TICKET_NOT_FOUND(6001, "电子票不存在"),
    TICKET_ALREADY_USED(6002, "电子票已使用"),
    TICKET_INVALID(6003, "电子票无效"),
    TICKET_DECRYPT_FAILED(6004, "电子票解密失败"),
    TICKET_VERIFY_FAILED(6005, "电子票核销失败"),
    
    // 优惠券相关 (7xxx)
    COUPON_NOT_FOUND(7001, "优惠券不存在"),
    COUPON_EXPIRED(7002, "优惠券已过期"),
    COUPON_ALREADY_USED(7003, "优惠券已使用"),
    COUPON_NOT_AVAILABLE(7004, "优惠券不可用"),
    COUPON_CONDITION_NOT_MET(7005, "不满足优惠券使用条件"),
    
    // 场馆相关 (8xxx)
    VENUE_NOT_FOUND(8001, "场馆不存在"),
    
    // 艺人相关 (9xxx)
    ARTIST_NOT_FOUND(9001, "艺人不存在"),
    
    // 票档相关 (10xxx)
    FARE_NOT_FOUND(10001, "票档不存在"),
    
    // 参数相关
    INVALID_PARAM(400, "参数无效");
    
    private final Integer code;
    private final String message;
    
    ErrorCode(Integer code, String message) {
        this.code = code;
        this.message = message;
    }
    
    public Integer getCode() {
        return code;
    }
    
    public String getMessage() {
        return message;
    }
}
