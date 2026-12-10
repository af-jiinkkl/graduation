package com.example.demo.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.example.demo.entity.QrCode;
import org.apache.ibatis.annotations.Mapper;

/**
 * 电子票二维码 Mapper
 */
@Mapper
public interface QrCodeMapper extends BaseMapper<QrCode> {
}
