package com.example.demo.service;

import com.alibaba.fastjson2.JSONObject;
import com.example.demo.dto.WeatherDto;
import lombok.extern.slf4j.Slf4j;
import org.apache.http.impl.client.HttpClients;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.http.client.HttpComponentsClientHttpRequestFactory;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.math.BigDecimal;
import java.math.RoundingMode;

@Service
@Slf4j
public class WeatherService {

    @Value("${weather.api-key}")
    private String apiKey;

    @Value("${weather.api-url}")
    private String apiUrl;

    private final RestTemplate restTemplate;

    public WeatherService() {
        // 使用 HttpClient 并启用 gzip 支持
        HttpComponentsClientHttpRequestFactory clientHttpRequestFactory = new HttpComponentsClientHttpRequestFactory(
                HttpClients.custom().build()
        );
        this.restTemplate = new RestTemplate(clientHttpRequestFactory);
    }

    /**
     * 获取实时天气
     * @param location 经纬度(lon,lat)或城市ID
     * @return 天气数据
     */
    public WeatherDto getNow(String location) {
        try {
            // 如果是经纬度格式（包含逗号），则进行精度处理
            if (location != null && location.contains(",")) {
                String[] parts = location.split(",");
                if (parts.length == 2) {
                    try {
                        BigDecimal lon = new BigDecimal(parts[0].trim()).setScale(2, RoundingMode.HALF_UP);
                        BigDecimal lat = new BigDecimal(parts[1].trim()).setScale(2, RoundingMode.HALF_UP);
                        location = lon + "," + lat;
                    } catch (NumberFormatException e) {
                        log.warn("Invalid coordinates format: {}", location);
                    }
                }
            }

            // 构建请求URL
            // apiUrl 已经包含了 /v7，所以这里只需要拼接 /weather/now
            String url = String.format("%s/weather/now?location=%s&lang=zh&key=%s", apiUrl, location, apiKey);
            log.info("Requesting weather data from: {}", url);

            // 发送请求
            ResponseEntity<String> response = restTemplate.getForEntity(url, String.class);
            
            if (response.getStatusCode().is2xxSuccessful() && response.getBody() != null) {
                JSONObject json = JSONObject.parseObject(response.getBody());
                String code = json.getString("code");
                
                if ("200".equals(code)) {
                    return json.getObject("now", WeatherDto.class);
                } else {
                    log.error("Weather API error: code={}, msg={}", code, response.getBody());
                }
            } else {
                log.error("Weather API HTTP error: status={}, body={}", response.getStatusCode(), response.getBody());
            }
        } catch (Exception e) {
            log.error("Failed to get weather data for location: " + location, e);
        }
        return null;
    }
}
