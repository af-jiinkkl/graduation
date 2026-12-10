package com.example.demo.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.example.demo.entity.Concert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 演唱会 Mapper
 */
@Mapper
public interface ConcertMapper extends BaseMapper<Concert> {
    /**
     * 查询热门演唱会（按销量排序）
     * @param limit 限制数量
     * @return 演唱会列表
     */
    List<Concert> selectPopularConcerts(@Param("limit") int limit);
}
