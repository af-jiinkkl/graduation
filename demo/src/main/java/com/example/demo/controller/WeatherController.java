package com.example.demo.controller;

import com.example.demo.common.Result;
import com.example.demo.dto.WeatherDto;
import com.example.demo.service.WeatherService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/weather")
public class WeatherController {

    @Autowired
    private WeatherService weatherService;

    /**
     * 获取实时天气
     * @param location 经纬度(lon,lat)或城市ID
     */
    @GetMapping("/now")
    public Result<WeatherDto> getNow(@RequestParam String location) {
        WeatherDto weather = weatherService.getNow(location);
        if (weather != null) {
            return Result.success(weather);
        }
        return Result.error(500, "获取天气信息失败");
    }
}
