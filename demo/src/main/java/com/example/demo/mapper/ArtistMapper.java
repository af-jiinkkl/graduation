package com.example.demo.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.example.demo.entity.Artist;
import org.apache.ibatis.annotations.Mapper;

/**
 * 艺人 Mapper
 */
@Mapper
public interface ArtistMapper extends BaseMapper<Artist> {
}
