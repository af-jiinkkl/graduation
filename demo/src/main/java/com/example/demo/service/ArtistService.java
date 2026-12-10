package com.example.demo.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.IService;
import com.example.demo.entity.Artist;

/**
 * 艺人服务接口
 */
public interface ArtistService extends IService<Artist> {
    
    /**
     * 创建艺人
     * @param name 艺人名称
     * @param bio 艺人简介
     * @param type 艺人类型
     * @param genre 音乐风格
     * @param country 国籍
     * @param profileImageUrl 头像URL
     * @param headerImageUrl 封面图URL
     * @return 创建的艺人
     */
    Artist createArtist(String name, String bio, Integer type, String genre, String country, 
                       String profileImageUrl, String headerImageUrl);
    
    /**
     * 更新艺人信息
     * @param artistId 艺人ID
     * @param name 艺人名称
     * @param bio 艺人简介
     * @param type 艺人类型
     * @param genre 音乐风格
     * @param country 国籍
     * @param profileImageUrl 头像URL
     * @param headerImageUrl 封面图URL
     * @return 更新后的艺人
     */
    Artist updateArtist(Integer artistId, String name, String bio, Integer type, String genre, 
                       String country, String profileImageUrl, String headerImageUrl);
    
    /**
     * 删除艺人
     * @param artistId 艺人ID
     */
    void deleteArtist(Integer artistId);
    
    /**
     * 查询艺人列表（支持分页和按音乐风格筛选）
     * @param page 页码
     * @param size 每页大小
     * @param genre 音乐风格（可选）
     * @return 艺人分页列表
     */
    IPage<Artist> getArtistList(Integer page, Integer size, String genre);
    
    /**
     * 查询艺人详情
     * @param artistId 艺人ID
     * @return 艺人详情
     */
    Artist getArtistDetail(Integer artistId);
    
    /**
     * 按艺人名称搜索
     * @param name 艺人名称
     * @param page 页码
     * @param size 每页大小
     * @return 艺人分页列表
     */
    IPage<Artist> searchArtistByName(String name, Integer page, Integer size);
    
    /**
     * 获取所有艺人（用于导出）
     */
    java.util.List<Artist> getAllArtists();
}
