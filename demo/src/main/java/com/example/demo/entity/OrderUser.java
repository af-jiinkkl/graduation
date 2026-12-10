package com.example.demo.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 用户和订单的关联表
 */
@TableName("order_user")
public class OrderUser implements Serializable {
    
    private static final long serialVersionUID = 1L;
    
    /**
     * 主键
     */
    @TableId(type = IdType.INPUT)
    private Integer id;
    
    /**
     * 用户id
     */
    private Integer userId;
    
    /**
     * 订单id
     */
    private Integer orderId;
    
    /**
     * 下单时的用户名
     */
    private String snapshotUsername;
    
    /**
     * 下单时的邮箱
     */
    private String snapshotEmail;
    
    /**
     * 下单时的手机号
     */
    private String snapshotPhone;
    
    /**
     * 创建时间
     */
    private LocalDateTime createTime;
    
    // Getters and Setters
    
    public Integer getId() {
        return id;
    }
    
    public void setId(Integer id) {
        this.id = id;
    }
    
    public Integer getUserId() {
        return userId;
    }
    
    public void setUserId(Integer userId) {
        this.userId = userId;
    }
    
    public Integer getOrderId() {
        return orderId;
    }
    
    public void setOrderId(Integer orderId) {
        this.orderId = orderId;
    }
    
    public String getSnapshotUsername() {
        return snapshotUsername;
    }
    
    public void setSnapshotUsername(String snapshotUsername) {
        this.snapshotUsername = snapshotUsername;
    }
    
    public String getSnapshotEmail() {
        return snapshotEmail;
    }
    
    public void setSnapshotEmail(String snapshotEmail) {
        this.snapshotEmail = snapshotEmail;
    }
    
    public String getSnapshotPhone() {
        return snapshotPhone;
    }
    
    public void setSnapshotPhone(String snapshotPhone) {
        this.snapshotPhone = snapshotPhone;
    }
    
    public LocalDateTime getCreateTime() {
        return createTime;
    }
    
    public void setCreateTime(LocalDateTime createTime) {
        this.createTime = createTime;
    }
}
