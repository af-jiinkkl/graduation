package com.example.demo.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.example.demo.common.ErrorCode;
import com.example.demo.entity.Venue;
import com.example.demo.exception.BusinessException;
import com.example.demo.mapper.VenueMapper;
import com.example.demo.service.VenueService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 场馆服务实现类
 */
@Service
public class VenueServiceImpl extends ServiceImpl<VenueMapper, Venue> implements VenueService {
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public Venue createVenue(String name, String city, String position, BigDecimal latitude, BigDecimal longitude, String description, String layoutImageUrl) {
        Venue venue = new Venue();
        venue.setName(name);
        venue.setCity(city);
        venue.setPosition(position);
        venue.setLatitude(latitude);
        venue.setLongitude(longitude);
        venue.setDescription(description);
        venue.setLayoutImageUrl(layoutImageUrl);
        venue.setStatus(1); // 1-启用
        venue.setCreateTime(LocalDateTime.now());
        venue.setUpdataTime(LocalDateTime.now());
        
        this.save(venue);
        
        return venue;
    }
    
    @Override
    public IPage<Venue> getVenueList(Integer page, Integer size, String city) {
        Page<Venue> pageParam = new Page<>(page, size);
        LambdaQueryWrapper<Venue> queryWrapper = new LambdaQueryWrapper<>();
        
        // 按城市筛选
        if (city != null && !city.isEmpty()) {
            queryWrapper.eq(Venue::getCity, city);
        }
        
        // 只查询启用的场馆
        queryWrapper.eq(Venue::getStatus, 1);
        
        // 按创建时间倒序
        queryWrapper.orderByDesc(Venue::getCreateTime);
        
        return this.page(pageParam, queryWrapper);
    }
    
    @Override
    public Venue getVenueDetail(Integer venueId) {
        Venue venue = this.getById(venueId);
        if (venue == null) {
            throw new BusinessException(ErrorCode.VENUE_NOT_FOUND);
        }
        
        return venue;
    }
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public Venue updateVenue(Integer venueId, String name, String city, String position, BigDecimal latitude, BigDecimal longitude, String description, String layoutImageUrl) {
        Venue venue = this.getById(venueId);
        if (venue == null) {
            throw new BusinessException(ErrorCode.VENUE_NOT_FOUND);
        }
        
        if (name != null && !name.isEmpty()) {
            venue.setName(name);
        }
        if (city != null && !city.isEmpty()) {
            venue.setCity(city);
        }
        if (position != null) {
            venue.setPosition(position);
        }
        if (latitude != null) {
            venue.setLatitude(latitude);
        }
        if (longitude != null) {
            venue.setLongitude(longitude);
        }
        if (description != null) {
            venue.setDescription(description);
        }
        if (layoutImageUrl != null) {
            venue.setLayoutImageUrl(layoutImageUrl);
        }
        
        venue.setUpdataTime(LocalDateTime.now());
        this.updateById(venue);
        
        return venue;
    }
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteVenue(Integer venueId) {
        Venue venue = this.getById(venueId);
        if (venue == null) {
            throw new BusinessException(ErrorCode.VENUE_NOT_FOUND);
        }
        
        // 软删除：将状态设置为0
        venue.setStatus(0);
        venue.setUpdataTime(LocalDateTime.now());
        this.updateById(venue);
    }
    
    @Override
    public java.util.List<Venue> getAllVenues() {
        LambdaQueryWrapper<Venue> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(Venue::getStatus, 1);
        queryWrapper.orderByDesc(Venue::getCreateTime);
        return this.list(queryWrapper);
    }
}
