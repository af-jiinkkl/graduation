package com.example.demo.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.example.demo.common.ErrorCode;
import com.example.demo.entity.Artist;
import com.example.demo.exception.BusinessException;
import com.example.demo.mapper.ArtistMapper;
import com.example.demo.service.ArtistService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

/**
 * 艺人服务实现类
 */
@Service
public class ArtistServiceImpl extends ServiceImpl<ArtistMapper, Artist> implements ArtistService {
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public Artist createArtist(String name, String bio, Integer type, String genre, String country,
                              String profileImageUrl, String headerImageUrl) {
        Artist artist = new Artist();
        artist.setName(name);
        artist.setBio(bio);
        artist.setType(type);
        artist.setGenre(genre);
        artist.setCountry(country);
        artist.setProfileImageUrl(profileImageUrl);
        artist.setHeaderImageUrl(headerImageUrl);
        artist.setStatus("1"); // 1-启用
        artist.setCreateTime(LocalDateTime.now());
        artist.setUpdateTime(LocalDateTime.now());
        
        this.save(artist);
        
        return artist;
    }
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public Artist updateArtist(Integer artistId, String name, String bio, Integer type, String genre,
                              String country, String profileImageUrl, String headerImageUrl) {
        Artist artist = this.getById(artistId);
        if (artist == null) {
            throw new BusinessException(ErrorCode.ARTIST_NOT_FOUND);
        }
        
        if (name != null && !name.isEmpty()) {
            artist.setName(name);
        }
        if (bio != null && !bio.isEmpty()) {
            artist.setBio(bio);
        }
        if (type != null) {
            artist.setType(type);
        }
        if (genre != null && !genre.isEmpty()) {
            artist.setGenre(genre);
        }
        if (country != null && !country.isEmpty()) {
            artist.setCountry(country);
        }
        if (profileImageUrl != null && !profileImageUrl.isEmpty()) {
            artist.setProfileImageUrl(profileImageUrl);
        }
        if (headerImageUrl != null && !headerImageUrl.isEmpty()) {
            artist.setHeaderImageUrl(headerImageUrl);
        }
        
        artist.setUpdateTime(LocalDateTime.now());
        this.updateById(artist);
        
        return artist;
    }
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteArtist(Integer artistId) {
        Artist artist = this.getById(artistId);
        if (artist == null) {
            throw new BusinessException(ErrorCode.ARTIST_NOT_FOUND);
        }
        
        // 软删除：设置状态为禁用
        artist.setStatus("0");
        artist.setUpdateTime(LocalDateTime.now());
        this.updateById(artist);
    }
    
    @Override
    public IPage<Artist> getArtistList(Integer page, Integer size, String genre) {
        Page<Artist> pageParam = new Page<>(page, size);
        LambdaQueryWrapper<Artist> queryWrapper = new LambdaQueryWrapper<>();
        
        // 按音乐风格筛选
        if (genre != null && !genre.isEmpty()) {
            queryWrapper.eq(Artist::getGenre, genre);
        }
        
        // 只查询启用的艺人
        queryWrapper.eq(Artist::getStatus, "1");
        
        // 按创建时间倒序
        queryWrapper.orderByDesc(Artist::getCreateTime);
        
        return this.page(pageParam, queryWrapper);
    }
    
    @Override
    public Artist getArtistDetail(Integer artistId) {
        Artist artist = this.getById(artistId);
        if (artist == null) {
            throw new BusinessException(ErrorCode.ARTIST_NOT_FOUND);
        }
        
        return artist;
    }
    
    @Override
    public IPage<Artist> searchArtistByName(String name, Integer page, Integer size) {
        Page<Artist> pageParam = new Page<>(page, size);
        LambdaQueryWrapper<Artist> queryWrapper = new LambdaQueryWrapper<>();
        
        // 按名称模糊搜索
        if (name != null && !name.isEmpty()) {
            queryWrapper.like(Artist::getName, name);
        }
        
        // 只查询启用的艺人
        queryWrapper.eq(Artist::getStatus, "1");
        
        // 按创建时间倒序
        queryWrapper.orderByDesc(Artist::getCreateTime);
        
        return this.page(pageParam, queryWrapper);
    }
    
    @Override
    public java.util.List<Artist> getAllArtists() {
        LambdaQueryWrapper<Artist> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(Artist::getStatus, "1");
        queryWrapper.orderByDesc(Artist::getCreateTime);
        return this.list(queryWrapper);
    }
}
