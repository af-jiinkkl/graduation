package com.example.demo.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.example.demo.entity.Refund;

/**
 * 退款服务接口
 */
public interface RefundService {
    
    /**
     * 获取所有退款申请（实际为特定状态的订单）
     * 
     * @param page 页码
     * @param size 每页数量
     * @param status 订单状态（3-退款中, 4-已退款, 5-退款失败/拒绝）
     * @return 退款详情分页
     */
    IPage<RefundDetail> getAllRefunds(Integer page, Integer size, Integer status);
    
    /**
     * 同意退款（实际为将订单状态改为已退款）
     * 
     * @param orderId 订单ID
     * @param remark 备注
     */
    void approveRefund(Integer orderId, String remark);
    
    /**
     * 拒绝退款（实际为将订单状态改为退款失败/拒绝）
     * 
     * @param orderId 订单ID
     * @param remark 备注
     */
    void rejectRefund(Integer orderId, String remark);
    
    /**
     * 获取单个退款详情
     * 
     * @param orderId 订单ID
     * @return 退款详情
     */
    RefundDetail getRefundDetail(Integer orderId);
    
    /**
     * 获取所有退款记录（用于导出）
     */
    java.util.List<com.example.demo.dto.RefundExportDto> getAllRefundsForExport();
    
    /**
     * 退款详情类
     */
    class RefundDetail {
        private Refund refund;
        private com.example.demo.entity.Order order;
        private com.example.demo.entity.User user;
        private com.example.demo.entity.Concert concert;
        
        private String fareName;
        private Integer quantity;

        public String getFareName() {
            return fareName;
        }

        public void setFareName(String fareName) {
            this.fareName = fareName;
        }

        public Integer getQuantity() {
            return quantity;
        }

        public void setQuantity(Integer quantity) {
            this.quantity = quantity;
        }
        
        public Refund getRefund() {
            return refund;
        }
        
        public void setRefund(Refund refund) {
            this.refund = refund;
        }
        
        public com.example.demo.entity.Order getOrder() {
            return order;
        }
        
        public void setOrder(com.example.demo.entity.Order order) {
            this.order = order;
        }
        
        public com.example.demo.entity.User getUser() {
            return user;
        }
        
        public void setUser(com.example.demo.entity.User user) {
            this.user = user;
        }
        
        public com.example.demo.entity.Concert getConcert() {
            return concert;
        }
        
        public void setConcert(com.example.demo.entity.Concert concert) {
            this.concert = concert;
        }
    }
}
