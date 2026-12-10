package com.example.demo.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.example.demo.common.ErrorCode;
import com.example.demo.entity.*;
import com.example.demo.exception.BusinessException;
import com.example.demo.mapper.*;
import com.example.demo.service.ConcertService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

/**
 * 演唱会服务实现类
 */
@Service
@Slf4j
public class ConcertServiceImpl extends ServiceImpl<ConcertMapper, Concert> implements ConcertService {
    
    @Autowired
    private VenueMapper venueMapper;
    
    @Autowired
    private ArtistMapper artistMapper;
    
    @Autowired
    private FareMapper fareMapper;
    
    @Autowired
    private ConcertArtistMapper concertArtistMapper;
    
    @Autowired
    private RedisTemplate<String, Object> redisTemplate;
    
    @Autowired
    private OrderMapper orderMapper;

    @Autowired
    private com.example.demo.service.MessageService messageService;
    
    private static final String CONCERT_CACHE_KEY = "concert:detail:";
    private static final long CONCERT_CACHE_TTL = 30; // 30分钟
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public Concert createConcert(Concert concert, List<Integer> artistIds, List<FareInfo> fareList) {
        // 验证场馆是否存在
        if (concert.getVenueId() != null) {
            Venue venue = venueMapper.selectById(concert.getVenueId());
            if (venue == null) {
                throw new BusinessException(ErrorCode.VENUE_NOT_FOUND);
            }
        }
        
        // 验证艺人是否存在
        if (artistIds != null && !artistIds.isEmpty()) {
            for (Integer artistId : artistIds) {
                Artist artist = artistMapper.selectById(artistId);
                if (artist == null) {
                    throw new BusinessException(ErrorCode.ARTIST_NOT_FOUND);
                }
            }
        }
        
        // 设置默认状态和时间
        // 根据时间自动计算初始状态
        concert.setStatus(calculateStatus(concert.getDate(), concert.getSaleStartTime(), concert.getSaleEndTime()));
        concert.setCreateTime(LocalDateTime.now());
        concert.setUpdateTime(LocalDateTime.now());
        
        // 保存演唱会
        this.save(concert);
        
        // 保存艺人关联
        if (artistIds != null && !artistIds.isEmpty()) {
            for (Integer artistId : artistIds) {
                ConcertArtist concertArtist = new ConcertArtist();
                concertArtist.setConcertId(concert.getId());
                concertArtist.setArtistId(artistId);
                concertArtist.setCreatedTime(LocalDateTime.now());
                concertArtistMapper.insert(concertArtist);
            }
        }
        
        // 保存票档信息
        if (fareList != null && !fareList.isEmpty()) {
            for (FareInfo fareInfo : fareList) {
                Fare fare = new Fare();
                fare.setName(fareInfo.getName());
                fare.setVenueId(concert.getId()); // 注意：根据SQL，这里是venue_id字段，但实际存储的是concert_id
                fare.setPrice(fareInfo.getPrice());
                fare.setDescribe(fareInfo.getDescribe());
                fare.setStatus(1); // 1-可售
                fare.setTotalInventory(fareInfo.getTotalInventory());
                fare.setAvailableInventory(fareInfo.getTotalInventory());
                fare.setLockedInventory(0);
                fare.setSoldQuantity(0);
                fareMapper.insert(fare);
            }
        }
        
        return concert;
    }

    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public Concert updateConcert(Integer concertId, Concert concert, List<Integer> artistIds, List<FareInfo> fareList) {
        Concert existingConcert = this.getById(concertId);
        if (existingConcert == null) {
            throw new BusinessException(ErrorCode.CONCERT_NOT_FOUND);
        }
        
        // 验证场馆是否存在
        if (concert.getVenueId() != null) {
            Venue venue = venueMapper.selectById(concert.getVenueId());
            if (venue == null) {
                throw new BusinessException(ErrorCode.VENUE_NOT_FOUND);
            }
            existingConcert.setVenueId(concert.getVenueId());
        }
        
        // 更新演唱会信息
        if (concert.getName() != null && !concert.getName().isEmpty()) {
            existingConcert.setName(concert.getName());
        }
        if (concert.getDate() != null) {
            // 如果时间发生了变化，通知已购票用户
            if (!concert.getDate().equals(existingConcert.getDate())) {
                notifyUsersOfDateChange(existingConcert, concert.getDate());
            }
            existingConcert.setDate(concert.getDate());
        }
        if (concert.getDescription() != null) {
            existingConcert.setDescription(concert.getDescription());
        }
        if (concert.getPosterImageUrl() != null) {
            existingConcert.setPosterImageUrl(concert.getPosterImageUrl());
        }
        if (concert.getSaleStartTime() != null) {
            existingConcert.setSaleStartTime(concert.getSaleStartTime());
        }
        if (concert.getSaleEndTime() != null) {
            existingConcert.setSaleEndTime(concert.getSaleEndTime());
        }
        
        // 自动计算并更新状态（如果未手动指定特殊状态）
        // 仅当状态为 0(待售票) 或 1(售票中) 时自动流转，保留 2(售罄)、3(结束)、4(取消) 的手动/业务逻辑
        if (concert.getStatus() == null || concert.getStatus() == 0 || concert.getStatus() == 1) {
            existingConcert.setStatus(calculateStatus(
                existingConcert.getDate(), 
                existingConcert.getSaleStartTime(), 
                existingConcert.getSaleEndTime()
            ));
        } else if (concert.getStatus() != null) {
            // 如果显式传入了状态（如取消），则使用传入状态
            existingConcert.setStatus(concert.getStatus());
        }
        
        existingConcert.setUpdateTime(LocalDateTime.now());
        this.updateById(existingConcert);
        
        // 更新艺人关联（先删除旧的，再添加新的）
        if (artistIds != null) {
            // 删除旧的艺人关联
            LambdaQueryWrapper<ConcertArtist> deleteWrapper = new LambdaQueryWrapper<>();
            deleteWrapper.eq(ConcertArtist::getConcertId, concertId);
            concertArtistMapper.delete(deleteWrapper);
            
            // 添加新的艺人关联
            if (!artistIds.isEmpty()) {
                for (Integer artistId : artistIds) {
                    Artist artist = artistMapper.selectById(artistId);
                    if (artist == null) {
                        throw new BusinessException(ErrorCode.ARTIST_NOT_FOUND);
                    }
                    
                    ConcertArtist concertArtist = new ConcertArtist();
                    concertArtist.setConcertId(concertId);
                    concertArtist.setArtistId(artistId);
                    concertArtist.setCreatedTime(LocalDateTime.now());
                    concertArtistMapper.insert(concertArtist);
                }
            }
        }
        
        // 更新票档信息（先删除旧的，再添加新的）
        if (fareList != null) {
            // 删除旧的票档
            LambdaQueryWrapper<Fare> deleteFareWrapper = new LambdaQueryWrapper<>();
            deleteFareWrapper.eq(Fare::getVenueId, concertId);
            fareMapper.delete(deleteFareWrapper);
            
            // 添加新的票档
            if (!fareList.isEmpty()) {
                for (FareInfo fareInfo : fareList) {
                    Fare fare = new Fare();
                    fare.setName(fareInfo.getName());
                    fare.setVenueId(concertId);
                    fare.setPrice(fareInfo.getPrice());
                    fare.setDescribe(fareInfo.getDescribe());
                    fare.setStatus(1);
                    fare.setTotalInventory(fareInfo.getTotalInventory());
                    fare.setAvailableInventory(fareInfo.getTotalInventory());
                    fare.setLockedInventory(0);
                    fare.setSoldQuantity(0);
                    fareMapper.insert(fare);
                }
            }
        }
        
        // 清除Redis缓存
        redisTemplate.delete(CONCERT_CACHE_KEY + concertId);
        
        return existingConcert;
    }
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteConcert(Integer concertId) {
        Concert concert = this.getById(concertId);
        if (concert == null) {
            throw new BusinessException(ErrorCode.CONCERT_NOT_FOUND);
        }
        
        // 软删除：设置状态为已取消
        concert.setStatus(4); // 4-已取消
        concert.setUpdateTime(LocalDateTime.now());
        this.updateById(concert);
        
        // 清除Redis缓存
        redisTemplate.delete(CONCERT_CACHE_KEY + concertId);
    }
    
    @Override
    public IPage<com.example.demo.dto.ConcertListDto> getConcertList(Integer page, Integer size, String name, 
                                        LocalDateTime startDate, LocalDateTime endDate, String city) {
        Page<Concert> pageParam = new Page<>(page, size);
        LambdaQueryWrapper<Concert> queryWrapper = new LambdaQueryWrapper<>();
        
        // 按名称搜索
        if (name != null && !name.isEmpty()) {
            queryWrapper.like(Concert::getName, name);
        }
        
        // 按时间范围筛选
        if (startDate != null) {
            queryWrapper.ge(Concert::getDate, startDate);
        }
        if (endDate != null) {
            queryWrapper.le(Concert::getDate, endDate);
        }
        
        // 按地点筛选（需要关联场馆表）
        if (city != null && !city.isEmpty()) {
            LambdaQueryWrapper<Venue> venueWrapper = new LambdaQueryWrapper<>();
            venueWrapper.eq(Venue::getCity, city);
            List<Venue> venues = venueMapper.selectList(venueWrapper);
            if (!venues.isEmpty()) {
                List<Integer> venueIds = venues.stream()
                    .map(Venue::getId)
                    .collect(Collectors.toList());
                queryWrapper.in(Concert::getVenueId, venueIds);
            } else {
                // 如果没有找到匹配的场馆，返回空结果
                return new Page<>();
            }
        }
        
        // 只查询未取消的演唱会
        queryWrapper.ne(Concert::getStatus, 4);
        
        // 按演出时间正序
        queryWrapper.orderByAsc(Concert::getDate);
        
        Page<Concert> concertPage = this.page(pageParam, queryWrapper);
        
        // 转换为 DTO
        List<com.example.demo.dto.ConcertListDto> dtoList = concertPage.getRecords().stream().map(this::convertToDto).collect(Collectors.toList());
        
        Page<com.example.demo.dto.ConcertListDto> resultPage = new Page<>(concertPage.getCurrent(), concertPage.getSize(), concertPage.getTotal());
        resultPage.setRecords(dtoList);
        
        return resultPage;
    }
    
    @Override
    public ConcertDetail getConcertDetail(Integer concertId) {
        // 先尝试从Redis缓存获取
        String cacheKey = CONCERT_CACHE_KEY + concertId;
        ConcertDetail cachedDetail = (ConcertDetail) redisTemplate.opsForValue().get(cacheKey);
        if (cachedDetail != null) {
            return cachedDetail;
        }
        
        // 查询演唱会信息
        Concert concert = this.getById(concertId);
        if (concert == null) {
            throw new BusinessException(ErrorCode.CONCERT_NOT_FOUND);
        }
        
        // 查询场馆信息
        Venue venue = null;
        if (concert.getVenueId() != null) {
            venue = venueMapper.selectById(concert.getVenueId());
        }
        
        // 查询艺人信息
        LambdaQueryWrapper<ConcertArtist> caWrapper = new LambdaQueryWrapper<>();
        caWrapper.eq(ConcertArtist::getConcertId, concertId);
        List<ConcertArtist> concertArtists = concertArtistMapper.selectList(caWrapper);
        
        List<Artist> artists = null;
        if (concertArtists != null && !concertArtists.isEmpty()) {
            List<Integer> artistIds = concertArtists.stream()
                .map(ConcertArtist::getArtistId)
                .collect(Collectors.toList());
            artists = artistMapper.selectBatchIds(artistIds);
        }
        
        // 查询票档信息
        LambdaQueryWrapper<Fare> fareWrapper = new LambdaQueryWrapper<>();
        fareWrapper.eq(Fare::getVenueId, concertId);
        List<Fare> fares = fareMapper.selectList(fareWrapper);
        
        // 构造详情对象
        ConcertDetail detail = new ConcertDetail();
        detail.setConcert(concert);
        detail.setVenue(venue);
        detail.setArtists(artists);
        detail.setFares(fares);
        
        // 缓存到Redis，TTL 30分钟
        redisTemplate.opsForValue().set(cacheKey, detail, CONCERT_CACHE_TTL, TimeUnit.MINUTES);
        
        return detail;
    }

    @Override
    public List<com.example.demo.dto.ConcertListDto> getPopularConcerts(int limit) {
        List<Concert> concerts = baseMapper.selectPopularConcerts(limit);
        return concerts.stream().map(this::convertToDto).collect(Collectors.toList());
    }
    
    @Override
    public List<Concert> getAllConcerts() {
        LambdaQueryWrapper<Concert> queryWrapper = new LambdaQueryWrapper<>();
        // 不过滤状态，查询所有（除了完全删除的，如果有软删除逻辑）
        queryWrapper.orderByDesc(Concert::getDate);
        return this.list(queryWrapper);
    }
    
    // 辅助方法：将 Entity 转换为 DTO
    private com.example.demo.dto.ConcertListDto convertToDto(Concert concert) {
        com.example.demo.dto.ConcertListDto dto = new com.example.demo.dto.ConcertListDto();
        dto.setId(concert.getId());
        dto.setName(concert.getName());
        dto.setPosterImageUrl(concert.getPosterImageUrl());
        dto.setDate(concert.getDate());
        dto.setSaleStartTime(concert.getSaleStartTime());
        dto.setSaleEndTime(concert.getSaleEndTime());
        dto.setStatus(concert.getStatus());
        
        // 填充场馆信息
        if (concert.getVenueId() != null) {
            Venue venue = venueMapper.selectById(concert.getVenueId());
            if (venue != null) {
                dto.setVenueName(venue.getName());
                dto.setVenueAddress(venue.getPosition());
            }
        }
        
        // 填充艺人信息
        LambdaQueryWrapper<ConcertArtist> caWrapper = new LambdaQueryWrapper<>();
        caWrapper.eq(ConcertArtist::getConcertId, concert.getId());
        List<ConcertArtist> concertArtists = concertArtistMapper.selectList(caWrapper);
        
        if (concertArtists != null && !concertArtists.isEmpty()) {
            List<Integer> artistIds = concertArtists.stream()
                .map(ConcertArtist::getArtistId)
                .collect(Collectors.toList());
            List<Artist> artists = artistMapper.selectBatchIds(artistIds);
            if (artists != null) {
                List<String> artistNames = artists.stream()
                    .map(Artist::getName)
                    .collect(Collectors.toList());
                dto.setArtistNames(artistNames);
            }
        }
        
        return dto;
    }

    // 辅助方法：根据时间计算状态
    private Integer calculateStatus(LocalDateTime concertDate, LocalDateTime saleStartTime, LocalDateTime saleEndTime) {
        LocalDateTime now = LocalDateTime.now();
        
        // 1. 演出结束：当前时间 > 演出时间
        if (concertDate != null && now.isAfter(concertDate)) {
            return 3;
        }
        
        // 2. 售票相关判断
        if (saleStartTime != null && saleEndTime != null) {
            // 待售票：当前时间 < 售票开始时间
            if (now.isBefore(saleStartTime)) {
                return 0;
            }
            // 售票中：售票开始 <= 当前 <= 售票结束
            if (!now.isBefore(saleStartTime) && !now.isAfter(saleEndTime)) {
                return 1;
            }
            // 售票结束但演出未开始（如：演出前1小时截止售票）
            // 此时可设为 0(待售票/停止) 或保留原状。此处暂定为 0，具体看业务
            if (now.isAfter(saleEndTime)) {
                return 0; 
            }
        }
        
        return 0; // 默认待售票
    }

    /**
     * 通知用户演唱会时间变更
     */
    private void notifyUsersOfDateChange(Concert concert, LocalDateTime newDate) {
        try {
            // 查询所有已购票的用户
            List<Integer> userIds = orderMapper.selectUserIdsByConcertId(concert.getId());
            
            if (userIds != null && !userIds.isEmpty()) {
                String title = "演唱会时间变更通知";
                String content = String.format("尊敬的用户，您购买的演唱会【%s】演出时间已变更为：%s，请您合理安排时间。给您带来的不便敬请谅解。",
                        concert.getName(),
                        newDate.format(java.time.format.DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm")));
                
                // 批量发送消息
                messageService.sendBatchMessages(userIds, title, content, "system");
            }
        } catch (Exception e) {
            log.error("Failed to notify users of date change for concert: " + concert.getId(), e);
        }
    }
}
