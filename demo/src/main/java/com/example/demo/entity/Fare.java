package com.example.demo.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;

import java.io.Serializable;
import java.math.BigDecimal;

/**
 * 票档位表
 */
@TableName("fare")
public class Fare implements Serializable {
    
    private static final long serialVersionUID = 1L;
    
    /**
     * 主键
     */
    @TableId(type = IdType.AUTO)
    private Integer id;
    
    /**
     * 票档名称
     */
    private String name;
    
    /**
     * 演唱会id
     */
    private Integer venueId;
    
    /**
     * 价格
     */
    private BigDecimal price;
    
    /**
     * 票档描述
     */
    @TableField("`describe`")
    private String describe;
    
    /**
     * 票档状态，如：1-可售， 0-停售
     */
    private Integer status;
    
    /**
     * 该票档的总库存数量
     */
    private Integer totalInventory;
    
    /**
     * 当前可用库存数量
     */
    private Integer availableInventory;
    
    /**
     * 锁定库存数量（用户加入购物车但未支付的票数）
     */
    private Integer lockedInventory;
    
    /**
     * 已售出数量
     */
    private Integer soldQuantity;
    
    // Getters and Setters
    
    public Integer getId() {
        return id;
    }
    
    public void setId(Integer id) {
        this.id = id;
    }
    
    public String getName() {
        return name;
    }
    
    public void setName(String name) {
        this.name = name;
    }
    
    public Integer getVenueId() {
        return venueId;
    }
    
    public void setVenueId(Integer venueId) {
        this.venueId = venueId;
    }
    
    public BigDecimal getPrice() {
        return price;
    }
    
    public void setPrice(BigDecimal price) {
        this.price = price;
    }
    
    public String getDescribe() {
        return describe;
    }
    
    public void setDescribe(String describe) {
        this.describe = describe;
    }
    
    public Integer getStatus() {
        return status;
    }
    
    public void setStatus(Integer status) {
        this.status = status;
    }
    
    public Integer getTotalInventory() {
        return totalInventory;
    }
    
    public void setTotalInventory(Integer totalInventory) {
        this.totalInventory = totalInventory;
    }
    
    public Integer getAvailableInventory() {
        return availableInventory;
    }
    
    public void setAvailableInventory(Integer availableInventory) {
        this.availableInventory = availableInventory;
    }
    
    public Integer getLockedInventory() {
        return lockedInventory;
    }
    
    public void setLockedInventory(Integer lockedInventory) {
        this.lockedInventory = lockedInventory;
    }
    
    public Integer getSoldQuantity() {
        return soldQuantity;
    }
    
    public void setSoldQuantity(Integer soldQuantity) {
        this.soldQuantity = soldQuantity;
    }
}
