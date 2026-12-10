package com.example.demo.entity;

import com.alibaba.excel.annotation.ExcelProperty;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonFormat;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 演唱会表
 */
@TableName("concert")
public class Concert implements Serializable {
    
    private static final long serialVersionUID = 1L;
    
    /**
     * 主键
     */
    @TableId(type = IdType.AUTO)
    @ExcelProperty("ID")
    private Integer id;
    
    /**
     * 演唱会名称
     */
    @ExcelProperty("演唱会名称")
    private String name;
    
    /**
     * 场馆ID
     */
    @ExcelProperty("场馆ID")
    private Integer venueId;
    
    /**
     * 演出具体日期和时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @ExcelProperty("演出时间")
    private LocalDateTime date;
    
    /**
     * 演唱会详细介绍、演出曲目单等
     */
    @ExcelProperty("描述")
    private String description;
    
    /**
     * 宣传海报的图片链接
     */
    private String posterImageUrl;
    
    /**
     * 公开售票开始时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @ExcelProperty("售票开始时间")
    private LocalDateTime saleStartTime;
    
    /**
     * 售票截止时间（通常是演出开始前）
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @ExcelProperty("售票截止时间")
    private LocalDateTime saleEndTime;
    
    /**
     * 演唱会状态，如：0-待售票， 1-售票中， 2-票已售罄， 3-演出结束， 4-已取消
     */
    @ExcelProperty("状态")
    private Integer status;
    
    /**
     * 记录创建时间
     */
    @ExcelProperty("创建时间")
    private LocalDateTime createTime;
    
    /**
     * 记录最后更新时间
     */
    private LocalDateTime updateTime;
    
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
    
    public LocalDateTime getDate() {
        return date;
    }
    
    public void setDate(LocalDateTime date) {
        this.date = date;
    }
    
    public String getDescription() {
        return description;
    }
    
    public void setDescription(String description) {
        this.description = description;
    }
    
    public String getPosterImageUrl() {
        return posterImageUrl;
    }
    
    public void setPosterImageUrl(String posterImageUrl) {
        this.posterImageUrl = posterImageUrl;
    }
    
    public LocalDateTime getSaleStartTime() {
        return saleStartTime;
    }
    
    public void setSaleStartTime(LocalDateTime saleStartTime) {
        this.saleStartTime = saleStartTime;
    }
    
    public LocalDateTime getSaleEndTime() {
        return saleEndTime;
    }
    
    public void setSaleEndTime(LocalDateTime saleEndTime) {
        this.saleEndTime = saleEndTime;
    }
    
    public Integer getStatus() {
        return status;
    }
    
    public void setStatus(Integer status) {
        this.status = status;
    }
    
    public LocalDateTime getCreateTime() {
        return createTime;
    }
    
    public void setCreateTime(LocalDateTime createTime) {
        this.createTime = createTime;
    }
    
    public LocalDateTime getUpdateTime() {
        return updateTime;
    }
    
    public void setUpdateTime(LocalDateTime updateTime) {
        this.updateTime = updateTime;
    }
}
