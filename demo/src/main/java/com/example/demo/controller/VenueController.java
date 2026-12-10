package com.example.demo.controller;

import cn.dev33.satoken.annotation.SaCheckRole;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.example.demo.common.Result;
import com.example.demo.entity.Venue;
import com.example.demo.service.VenueService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import javax.validation.constraints.NotBlank;

import com.alibaba.excel.EasyExcel;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.net.URLEncoder;
import java.util.List;

/**
 * 场馆控制器
 */
@RestController
@RequestMapping("/venues")
@Validated
public class VenueController {
    
    @Autowired
    private VenueService venueService;
    
    @Autowired
    private com.example.demo.service.FileUploadService fileUploadService;
    
    /**
     * 导出场馆列表
     */
    @GetMapping("/export")
    @SaCheckRole("admin")
    public void exportVenues(HttpServletResponse response) throws IOException {
        response.setContentType("application/vnd.ms-excel");
        response.setCharacterEncoding("utf-8");
        String fileName = URLEncoder.encode("场馆列表", "UTF-8");
        response.setHeader("Content-disposition", "attachment;filename=" + fileName + ".xlsx");
        
        List<Venue> venues = venueService.getAllVenues();
        EasyExcel.write(response.getOutputStream(), Venue.class).sheet("场馆").doWrite(venues);
    }
    
    /**
     * 上传场馆布局图（管理员权限）
     */
    @PostMapping("/upload-layout")
    @SaCheckRole("admin")
    public Result<com.example.demo.dto.FileUploadResponse> uploadLayoutImage(
            @RequestParam("file") org.springframework.web.multipart.MultipartFile file) {
        try {
            com.example.demo.dto.FileUploadResponse response = fileUploadService.uploadLayoutImage(file);
            return Result.success(response);
        } catch (IllegalArgumentException e) {
            return Result.error(400, e.getMessage());
        } catch (java.io.IOException e) {
            return Result.error(500, e.getMessage() != null ? e.getMessage() : "文件上传失败");
        }
    }
    
    /**
     * 创建场馆（管理员权限）
     */
    @PostMapping
    @SaCheckRole("admin")
    public Result<Venue> createVenue(@RequestBody CreateVenueRequest request) {
        Venue venue = venueService.createVenue(
            request.getName(),
            request.getCity(),
            request.getPosition(),
            request.getLatitude(),
            request.getLongitude(),
            request.getDescription(),
            request.getLayoutImageUrl()
        );
        return Result.success(venue);
    }
    
    /**
     * 查询场馆列表
     */
    @GetMapping
    public Result<IPage<Venue>> getVenueList(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer size,
            @RequestParam(required = false) String city) {
        IPage<Venue> venueList = venueService.getVenueList(page, size, city);
        return Result.success(venueList);
    }
    
    /**
     * 查询场馆详情
     */
    @GetMapping("/{venueId}")
    public Result<Venue> getVenueDetail(@PathVariable Integer venueId) {
        Venue venue = venueService.getVenueDetail(venueId);
        return Result.success(venue);
    }
    
    /**
     * 更新场馆（管理员权限）
     */
    @PutMapping("/{venueId}")
    @SaCheckRole("admin")
    public Result<Venue> updateVenue(
            @PathVariable Integer venueId,
            @RequestBody UpdateVenueRequest request) {
        Venue venue = venueService.updateVenue(
            venueId,
            request.getName(),
            request.getCity(),
            request.getPosition(),
            request.getLatitude(),
            request.getLongitude(),
            request.getDescription(),
            request.getLayoutImageUrl()
        );
        return Result.success(venue);
    }
    
    /**
     * 删除场馆（管理员权限）
     */
    @DeleteMapping("/{venueId}")
    @SaCheckRole("admin")
    public Result<Void> deleteVenue(@PathVariable Integer venueId) {
        venueService.deleteVenue(venueId);
        return Result.success(null);
    }
    
    // ========== 请求对象 ==========
    
    /**
     * 创建场馆请求
     */
    public static class CreateVenueRequest {
        @NotBlank(message = "场馆名称不能为空")
        private String name;
        
        @NotBlank(message = "所在城市不能为空")
        private String city;
        
        private String position;
        private BigDecimal latitude;
        private BigDecimal longitude;
        private String description;
        private String layoutImageUrl;
        
        public String getName() {
            return name;
        }
        
        public void setName(String name) {
            this.name = name;
        }
        
        public String getCity() {
            return city;
        }
        
        public void setCity(String city) {
            this.city = city;
        }
        
        public String getPosition() {
            return position;
        }
        
        public void setPosition(String position) {
            this.position = position;
        }

        public BigDecimal getLatitude() {
            return latitude;
        }

        public void setLatitude(BigDecimal latitude) {
            this.latitude = latitude;
        }

        public BigDecimal getLongitude() {
            return longitude;
        }

        public void setLongitude(BigDecimal longitude) {
            this.longitude = longitude;
        }
        
        public String getDescription() {
            return description;
        }
        
        public void setDescription(String description) {
            this.description = description;
        }
        
        public String getLayoutImageUrl() {
            return layoutImageUrl;
        }
        
        public void setLayoutImageUrl(String layoutImageUrl) {
            this.layoutImageUrl = layoutImageUrl;
        }
    }
    
    /**
     * 更新场馆请求
     */
    public static class UpdateVenueRequest {
        private String name;
        private String city;
        private String position;
        private BigDecimal latitude;
        private BigDecimal longitude;
        private String description;
        private String layoutImageUrl;
        
        public String getName() {
            return name;
        }
        
        public void setName(String name) {
            this.name = name;
        }
        
        public String getCity() {
            return city;
        }
        
        public void setCity(String city) {
            this.city = city;
        }
        
        public String getPosition() {
            return position;
        }
        
        public void setPosition(String position) {
            this.position = position;
        }

        public BigDecimal getLatitude() {
            return latitude;
        }

        public void setLatitude(BigDecimal latitude) {
            this.latitude = latitude;
        }

        public BigDecimal getLongitude() {
            return longitude;
        }

        public void setLongitude(BigDecimal longitude) {
            this.longitude = longitude;
        }
        
        public String getDescription() {
            return description;
        }
        
        public void setDescription(String description) {
            this.description = description;
        }
        
        public String getLayoutImageUrl() {
            return layoutImageUrl;
        }
        
        public void setLayoutImageUrl(String layoutImageUrl) {
            this.layoutImageUrl = layoutImageUrl;
        }
    }
}
