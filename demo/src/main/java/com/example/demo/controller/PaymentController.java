package com.example.demo.controller;

import cn.dev33.satoken.annotation.SaCheckLogin;
import cn.dev33.satoken.stp.StpUtil;
import com.example.demo.common.Result;
import com.example.demo.service.PaymentService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import java.util.HashMap;
import java.util.Map;

/**
 * 支付控制器
 */
@RestController
@RequestMapping("/payments")
public class PaymentController {
    
    private static final Logger logger = LoggerFactory.getLogger(PaymentController.class);
    
    @Autowired
    private PaymentService paymentService;
    
    /**
     * 创建支付
     */
    @PostMapping
    @SaCheckLogin
    public Result<String> createPayment(@RequestBody CreatePaymentRequest request) {
        Integer userId = StpUtil.getLoginIdAsInt();
        // 确保调用 Service 创建支付并返回表单
        String paymentForm = paymentService.createPayment(request.getOrderId(), userId);
        // 注意：这里返回的是 HTML 表单字符串
        return Result.success(paymentForm);
    }
    
    /**
     * 支付宝支付回调
     */
    @PostMapping("/callback/alipay")
    public String handleAlipayCallback(HttpServletRequest request) {
        try {
            // 获取支付宝回调参数
            Map<String, String> params = new HashMap<>();
            Map<String, String[]> requestParams = request.getParameterMap();
            
            for (String name : requestParams.keySet()) {
                String[] values = requestParams.get(name);
                String valueStr = "";
                for (int i = 0; i < values.length; i++) {
                    valueStr = (i == values.length - 1) ? valueStr + values[i] : valueStr + values[i] + ",";
                }
                params.put(name, valueStr);
            }
            
            // 处理支付回调
            paymentService.handlePaymentCallback(params);
            
            return "success";
        } catch (Exception e) {
            logger.error("处理支付回调失败", e);
            return "fail";
        }
    }
    
    /**
     * 查询支付状态
     */
    @GetMapping("/status/{orderId}")
    @SaCheckLogin
    public Result<Integer> getPaymentStatus(@PathVariable Integer orderId) {
        Integer status = paymentService.getPaymentStatus(orderId);
        return Result.success(status);
    }
    
    /**
     * 申请退款
     */
    @PostMapping("/refund")
    @SaCheckLogin
    public Result<Boolean> refund(@RequestBody RefundRequest request) {
        Integer userId = StpUtil.getLoginIdAsInt();
        boolean result = paymentService.refund(request.getOrderId(), userId, request.getReason());
        return Result.success(result);
    }
    
    /**
     * 前端同步支付状态
     */
    @GetMapping("/syncReturn")
    @SaCheckLogin
    public Result<Boolean> syncReturn(@RequestParam("out_trade_no") String outTradeNo) {
        paymentService.syncPaymentStatus(outTradeNo);
        return Result.success(true);
    }
    
    // ========== 请求对象 ==========
    
    /**
     * 创建支付请求
     */
    public static class CreatePaymentRequest {
        private Integer orderId;
        
        public Integer getOrderId() {
            return orderId;
        }
        
        public void setOrderId(Integer orderId) {
            this.orderId = orderId;
        }
    }
    
    /**
     * 退款请求
     */
    public static class RefundRequest {
        private Integer orderId;
        private String reason;
        
        public Integer getOrderId() {
            return orderId;
        }
        
        public void setOrderId(Integer orderId) {
            this.orderId = orderId;
        }
        
        public String getReason() {
            return reason;
        }
        
        public void setReason(String reason) {
            this.reason = reason;
        }
    }
}
