package com.example.demo.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.IService;
import com.example.demo.entity.Venue;

import java.math.BigDecimal;

/**
 * 场馆服务接口
 */
public interface VenueService extends IService<Venue> {
    
    /**
     * 创建场馆
     * @param name 场馆名称
     * @param city 所在城市
     * @param position 详细位置
     * @param latitude 纬度
     * @param longitude 经度
     * @param description 描述
     * @param layoutImageUrl 座位分布图URL
     * @return 创建的场馆
     */
    Venue createVenue(String name, String city, String position, BigDecimal latitude, BigDecimal longitude, String description, String layoutImageUrl);
    
    /**
     * 查询场馆列表（支持分页和按城市筛选）
     * @param page 页码
     * @param size 每页大小
     * @param city 城市（可选）
     * @return 场馆分页列表
     */
    IPage<Venue> getVenueList(Integer page, Integer size, String city);
    
    /**
     * 查询场馆详情
     * @param venueId 场馆ID
     * @return 场馆详情
     */
    Venue getVenueDetail(Integer venueId);
    
    /**
     * 更新场馆
     * @param venueId 场馆ID
     * @param name 场馆名称
     * @param city 所在城市
     * @param position 详细位置
     * @param latitude 纬度
     * @param longitude 经度
     * @param description 描述
     * @param layoutImageUrl 座位分布图URL
     * @return 更新后的场馆
     */
    Venue updateVenue(Integer venueId, String name, String city, String position, BigDecimal latitude, BigDecimal longitude, String description, String layoutImageUrl);
    
    /**
     * 删除场馆
     * @param venueId 场馆ID
     */
    void deleteVenue(Integer venueId);
    
    /**
     * 获取所有场馆（用于导出）
     */
    java.util.List<Venue> getAllVenues();
}
