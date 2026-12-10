package com.example.demo.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.example.demo.entity.ConcertArtist;
import org.apache.ibatis.annotations.Mapper;

/**
 * 演唱会艺人关联 Mapper
 */
@Mapper
public interface ConcertArtistMapper extends BaseMapper<ConcertArtist> {
}
