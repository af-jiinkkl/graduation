package com.example.demo.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

/**
 * 电子票异步生成服务
 *
 * 独立成 Bean 调用，避免在同一个类内部调用 @Async 方法导致代理失效。
 */
@Service
public class AsyncTicketService {

    private static final Logger logger = LoggerFactory.getLogger(AsyncTicketService.class);

    @Autowired
    private ETicketService eTicketService;

    /**
     * 异步生成订单对应的电子票
     *
     * @param orderId 订单ID
     */
    @Async("taskExecutor")
    public void generateTicketAsync(Integer orderId) {
        try {
            logger.info("开始异步生成电子票，订单ID: {}", orderId);
            eTicketService.generateETicket(orderId);
            logger.info("异步生成电子票成功，订单ID: {}", orderId);
        } catch (Exception e) {
            // 出票失败不影响支付结果，记录日志后由人工补偿
            logger.error("异步生成电子票失败，订单ID: {}", orderId, e);
        }
    }
}
