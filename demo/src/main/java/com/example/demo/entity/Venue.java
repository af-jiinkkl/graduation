package com.example.demo.entity;

import com.alibaba.excel.annotation.ExcelProperty;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 场馆表
 */
@TableName("venue")
public class Venue implements Serializable {
    
    private static final long serialVersionUID = 1L;
    
    @TableId(type = IdType.AUTO)
    @ExcelProperty("ID")
    private Integer id;
    
    private Integer concertId;
    
    @ExcelProperty("场馆名称")
    private String name;
    
    @ExcelProperty("城市")
    private String city;
    
    @ExcelProperty("详细位置")
    private String position;
    
    @ExcelProperty("纬度")
    private BigDecimal latitude;
    
    @ExcelProperty("经度")
    private BigDecimal longitude;
    
    @ExcelProperty("描述")
    private String description;
    
    private Integer status;
    
    @ExcelProperty("创建时间")
    private LocalDateTime createTime;
    
    private LocalDateTime updataTime;
    
    private String layoutImageUrl;
    
    public Integer getId() {
        return id;
    }
    
    public void setId(Integer id) {
        this.id = id;
    }
    
    public Integer getConcertId() {
        return concertId;
    }
    
    public void setConcertId(Integer concertId) {
        this.concertId = concertId;
    }
    
    public String getName() {
        return name;
    }
    
    public void setName(String name) {
        this.name = name;
    }
    
    public String getCity() {
        return city;
    }
    
    public void setCity(String city) {
        this.city = city;
    }
    
    public String getPosition() {
        return position;
    }
    
    public void setPosition(String position) {
        this.position = position;
    }

    public BigDecimal getLatitude() {
        return latitude;
    }

    public void setLatitude(BigDecimal latitude) {
        this.latitude = latitude;
    }

    public BigDecimal getLongitude() {
        return longitude;
    }

    public void setLongitude(BigDecimal longitude) {
        this.longitude = longitude;
    }
    
    public String getDescription() {
        return description;
    }
    
    public void setDescription(String description) {
        this.description = description;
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
    
    public LocalDateTime getUpdataTime() {
        return updataTime;
    }
    
    public void setUpdataTime(LocalDateTime updataTime) {
        this.updataTime = updataTime;
    }
    
    public String getLayoutImageUrl() {
        return layoutImageUrl;
    }
    
    public void setLayoutImageUrl(String layoutImageUrl) {
        this.layoutImageUrl = layoutImageUrl;
    }
}
