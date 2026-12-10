package com.example.demo.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.example.demo.entity.Order;

/**
 * 订单服务接口
 */
public interface OrderService {
    
    /**
     * 创建订单
     * @param userId 用户ID
     * @param fareId 票档ID
     * @param quantity 购买数量
     * @return 订单对象
     */
    Order createOrder(Integer userId, Integer fareId, Integer quantity);
    
    /**
     * 查询用户订单列表
     * @param userId 用户ID
     * @param page 页码
     * @param size 每页大小
     * @param status 订单状态（可选）
     * @return 订单分页列表
     */
    IPage<Order> getUserOrders(Integer userId, Integer page, Integer size, Integer status);
    
    /**
     * 查询订单详情
     * @param orderId 订单ID
     * @param userId 用户ID（用于权限验证）
     * @return 订单对象
     */
    Order getOrderDetail(Integer orderId, Integer userId);
    
    /**
     * 取消订单
     * @param orderId 订单ID
     * @param userId 用户ID（用于权限验证）
     */
    void cancelOrder(Integer orderId, Integer userId);
    
    /**
     * 处理订单超时
     * @param orderId 订单ID
     */
    void handleOrderTimeout(Integer orderId);
    
    /**
     * 管理员查询所有订单列表
     * @param page 页码
     * @param size 每页大小
     * @param status 订单状态（可选）
     * @return 订单分页列表
     */
    IPage<Order> getAllOrders(Integer page, Integer size, Integer status);
    
    /**
     * 管理员查询订单详情（无需权限验证）
     * @param orderId 订单ID
     * @return 订单详情
     */
    Order getOrderDetailByAdmin(Integer orderId);
    
    /**
     * 删除订单（逻辑删除或物理删除，视业务需求而定）
     * 
     * @param orderId 订单ID
     */
    void deleteOrder(Integer orderId);
    
    /**
     * 获取所有订单（用于导出）
     */
    java.util.List<Order> getAllOrdersForExport();
}
