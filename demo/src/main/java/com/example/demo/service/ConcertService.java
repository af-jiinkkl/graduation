package com.example.demo.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.IService;
import com.example.demo.entity.Concert;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 演唱会服务接口
 */
public interface ConcertService extends IService<Concert> {
    
    /**
     * 创建演唱会（包含票档信息和艺人关联）
     * @param concert 演唱会信息
     * @param artistIds 艺人ID列表
     * @param fareList 票档信息列表
     * @return 创建的演唱会
     */
    Concert createConcert(Concert concert, List<Integer> artistIds, List<FareInfo> fareList);
    
    /**
     * 更新演唱会信息
     * @param concertId 演唱会ID
     * @param concert 演唱会信息
     * @param artistIds 艺人ID列表
     * @param fareList 票档信息列表
     * @return 更新后的演唱会
     */
    Concert updateConcert(Integer concertId, Concert concert, List<Integer> artistIds, List<FareInfo> fareList);
    
    /**
     * 删除演唱会
     * @param concertId 演唱会ID
     */
    void deleteConcert(Integer concertId);
    
    /**
     * 查询演唱会列表（支持分页、按名称搜索、按时间范围筛选、按地点筛选）
     * @param page 页码
     * @param size 每页大小
     * @param name 演唱会名称（可选）
     * @param startDate 开始日期（可选）
     * @param endDate 结束日期（可选）
     * @param city 城市（可选）
     * @return 演唱会分页列表
     */
    IPage<com.example.demo.dto.ConcertListDto> getConcertList(Integer page, Integer size, String name, 
                                  LocalDateTime startDate, LocalDateTime endDate, String city);
    
    /**
     * 查询演唱会详情（包含场馆、艺人、票档信息）
     * @param concertId 演唱会ID
     * @return 演唱会详情
     */
    ConcertDetail getConcertDetail(Integer concertId);

    /**
     * 获取热门演唱会列表
     * @param limit 数量
     * @return 演唱会列表
     */
    List<com.example.demo.dto.ConcertListDto> getPopularConcerts(int limit);
    
    /**
     * 获取所有演唱会（用于导出）
     */
    List<Concert> getAllConcerts();
    
    /**
     * 票档信息内部类
     */
    class FareInfo {
        private String name;
        private java.math.BigDecimal price;
        private String describe;
        private Integer totalInventory;
        
        public String getName() {
            return name;
        }
        
        public void setName(String name) {
            this.name = name;
        }
        
        public java.math.BigDecimal getPrice() {
            return price;
        }
        
        public void setPrice(java.math.BigDecimal price) {
            this.price = price;
        }
        
        public String getDescribe() {
            return describe;
        }
        
        public void setDescribe(String describe) {
            this.describe = describe;
        }
        
        public Integer getTotalInventory() {
            return totalInventory;
        }
        
        public void setTotalInventory(Integer totalInventory) {
            this.totalInventory = totalInventory;
        }
    }
    
    /**
     * 演唱会详情内部类
     */
    class ConcertDetail {
        private Concert concert;
        private com.example.demo.entity.Venue venue;
        private List<com.example.demo.entity.Artist> artists;
        private List<com.example.demo.entity.Fare> fares;
        
        public Concert getConcert() {
            return concert;
        }
        
        public void setConcert(Concert concert) {
            this.concert = concert;
        }
        
        public com.example.demo.entity.Venue getVenue() {
            return venue;
        }
        
        public void setVenue(com.example.demo.entity.Venue venue) {
            this.venue = venue;
        }
        
        public List<com.example.demo.entity.Artist> getArtists() {
            return artists;
        }
        
        public void setArtists(List<com.example.demo.entity.Artist> artists) {
            this.artists = artists;
        }
        
        public List<com.example.demo.entity.Fare> getFares() {
            return fares;
        }
        
        public void setFares(List<com.example.demo.entity.Fare> fares) {
            this.fares = fares;
        }
    }
}
