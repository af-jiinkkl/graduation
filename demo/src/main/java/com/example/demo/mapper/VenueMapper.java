package com.example.demo.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.example.demo.entity.Venue;
import org.apache.ibatis.annotations.Mapper;

/**
 * 场馆 Mapper
 */
@Mapper
public interface VenueMapper extends BaseMapper<Venue> {
}
