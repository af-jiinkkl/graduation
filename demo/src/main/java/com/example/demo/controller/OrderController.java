package com.example.demo.controller;

import cn.dev33.satoken.annotation.SaCheckLogin;
import cn.dev33.satoken.annotation.SaCheckRole;
import cn.dev33.satoken.stp.StpUtil;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.example.demo.common.Result;
import com.example.demo.entity.Order;
import com.example.demo.service.OrderService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.validation.constraints.NotNull;

import com.alibaba.excel.EasyExcel;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.net.URLEncoder;
import java.util.List;

/**
 * 订单控制器
 */
@RestController
@RequestMapping("/orders")
@Validated
public class OrderController {
    
    @Autowired
    private OrderService orderService;
    
    /**
     * 导出订单列表
     */
    @GetMapping("/export")
    @SaCheckRole("admin")
    public void exportOrders(HttpServletResponse response) throws IOException {
        response.setContentType("application/vnd.ms-excel");
        response.setCharacterEncoding("utf-8");
        String fileName = URLEncoder.encode("订单列表", "UTF-8");
        response.setHeader("Content-disposition", "attachment;filename=" + fileName + ".xlsx");
        
        List<Order> orders = orderService.getAllOrdersForExport();
        EasyExcel.write(response.getOutputStream(), Order.class).sheet("订单").doWrite(orders);
    }
    
    /**
     * 创建订单
     */
    @PostMapping
    @SaCheckLogin
    public Result<Order> createOrder(@RequestBody CreateOrderRequest request) {
        Integer userId = StpUtil.getLoginIdAsInt();
        Order order = orderService.createOrder(userId, request.getFareId(), request.getQuantity());
        return Result.success(order);
    }
    
    /**
     * 查询用户订单列表
     */
    @GetMapping
    @SaCheckLogin
    public Result<IPage<Order>> getUserOrders(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer size,
            @RequestParam(required = false) Integer status) {
        Integer userId = StpUtil.getLoginIdAsInt();
        IPage<Order> orders = orderService.getUserOrders(userId, page, size, status);
        return Result.success(orders);
    }
    
    /**
     * 查询订单详情
     */
    @GetMapping("/{orderId}")
    @SaCheckLogin
    public Result<Order> getOrderDetail(@PathVariable Integer orderId) {
        Integer userId = StpUtil.getLoginIdAsInt();
        Order order = orderService.getOrderDetail(orderId, userId);
        return Result.success(order);
    }
    
    /**
     * 取消订单
     */
    @PostMapping("/{orderId}/cancel")
    @SaCheckLogin
    public Result<Void> cancelOrder(@PathVariable Integer orderId) {
        Integer userId = StpUtil.getLoginIdAsInt();
        orderService.cancelOrder(orderId, userId);
        return Result.success(null);
    }
    
    /**
     * 管理员查询所有订单列表
     */
    @GetMapping("/admin/all")
    @SaCheckRole("admin")
    public Result<IPage<Order>> getAllOrders(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer size,
            @RequestParam(required = false) Integer status) {
        IPage<Order> orders = orderService.getAllOrders(page, size, status);
        return Result.success(orders);
    }
    
    /**
     * 管理员查询订单详情
     */
    @GetMapping("/admin/{orderId}")
    @SaCheckRole("admin")
    public Result<Order> getOrderDetailByAdmin(@PathVariable Integer orderId) {
        Order order = orderService.getOrderDetailByAdmin(orderId);
        return Result.success(order);
    }
    
    /**
     * 管理员删除订单
     */
    @DeleteMapping("/admin/{orderId}")
    @SaCheckRole("admin")
    public Result<Void> deleteOrder(@PathVariable Integer orderId) {
        orderService.deleteOrder(orderId);
        return Result.success();
    }
    
    // ========== 请求对象 ==========
    
    /**
     * 创建订单请求
     */
    public static class CreateOrderRequest {
        @NotNull(message = "票档ID不能为空")
        private Integer fareId;
        
        @NotNull(message = "购买数量不能为空")
        private Integer quantity;
        
        public Integer getFareId() {
            return fareId;
        }
        
        public void setFareId(Integer fareId) {
            this.fareId = fareId;
        }
        
        public Integer getQuantity() {
            return quantity;
        }
        
        public void setQuantity(Integer quantity) {
            this.quantity = quantity;
        }
    }
}
