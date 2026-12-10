package com.example.demo.controller;

import cn.dev33.satoken.annotation.SaCheckRole;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.example.demo.common.Result;
import com.example.demo.entity.Concert;
import com.example.demo.dto.FileUploadResponse;
import com.example.demo.service.ConcertService;
import com.fasterxml.jackson.annotation.JsonFormat;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.time.LocalDateTime;
import java.util.List;

import com.alibaba.excel.EasyExcel;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.net.URLEncoder;

/**
 * 演唱会控制器
 */
@RestController
@RequestMapping("/concerts")
@Validated
public class ConcertController {
    
    @Autowired
    private ConcertService concertService;
    @Autowired
    private com.example.demo.service.FileUploadService fileUploadService;
    
    /**
     * 导出演唱会列表
     */
    @GetMapping("/export")
    @SaCheckRole("admin")
    public void exportConcerts(HttpServletResponse response) throws IOException {
        response.setContentType("application/vnd.ms-excel");
        response.setCharacterEncoding("utf-8");
        String fileName = URLEncoder.encode("演唱会列表", "UTF-8");
        response.setHeader("Content-disposition", "attachment;filename=" + fileName + ".xlsx");
        
        List<Concert> concerts = concertService.getAllConcerts();
        EasyExcel.write(response.getOutputStream(), Concert.class).sheet("演唱会").doWrite(concerts);
    }
    
    /**
     * 创建演唱会（管理员权限）
     */
    @PostMapping
    @SaCheckRole("admin")
    public Result<Concert> createConcert(@RequestBody CreateConcertRequest request) {
        Concert concert = new Concert();
        concert.setName(request.getName());
        concert.setVenueId(request.getVenueId());
        concert.setDate(request.getDate());
        concert.setDescription(request.getDescription());
        concert.setPosterImageUrl(request.getPosterImageUrl());
        concert.setSaleStartTime(request.getSaleStartTime());
        concert.setSaleEndTime(request.getSaleEndTime());
        
        Concert created = concertService.createConcert(concert, request.getArtistIds(), request.getFareList());
        return Result.success(created);
    }
    
    /**
     * 更新演唱会（管理员权限）
     */
    @PutMapping("/{concertId}")
    @SaCheckRole("admin")
    public Result<Concert> updateConcert(
            @PathVariable Integer concertId,
            @RequestBody UpdateConcertRequest request) {
        Concert concert = new Concert();
        concert.setName(request.getName());
        concert.setVenueId(request.getVenueId());
        concert.setDate(request.getDate());
        concert.setDescription(request.getDescription());
        concert.setPosterImageUrl(request.getPosterImageUrl());
        concert.setSaleStartTime(request.getSaleStartTime());
        concert.setSaleEndTime(request.getSaleEndTime());
        concert.setStatus(request.getStatus());
        
        Concert updated = concertService.updateConcert(concertId, concert, request.getArtistIds(), request.getFareList());
        return Result.success(updated);
    }
    
    /**
     * 删除演唱会（管理员权限）
     */
    @DeleteMapping("/{concertId}")
    @SaCheckRole("admin")
    public Result<Void> deleteConcert(@PathVariable Integer concertId) {
        concertService.deleteConcert(concertId);
        return Result.success(null);
    }
    
    /**
     * 查询演唱会列表（支持分页和筛选参数）
     */
    @GetMapping
    public Result<IPage<com.example.demo.dto.ConcertListDto>> getConcertList(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer size,
            @RequestParam(required = false) String name,
            @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss") LocalDateTime startDate,
            @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss") LocalDateTime endDate,
            @RequestParam(required = false) String city) {
        IPage<com.example.demo.dto.ConcertListDto> concertList = concertService.getConcertList(page, size, name, startDate, endDate, city);
        return Result.success(concertList);
    }
    
    /**
     * 查询演唱会详情
     */
    @GetMapping("/{concertId}")
    public Result<ConcertService.ConcertDetail> getConcertDetail(@PathVariable Integer concertId) {
        ConcertService.ConcertDetail detail = concertService.getConcertDetail(concertId);
        return Result.success(detail);
    }

    /**
     * 获取热门演唱会（前10名）
     */
    @GetMapping("/popular")
    public Result<List<com.example.demo.dto.ConcertListDto>> getPopularConcerts() {
        List<com.example.demo.dto.ConcertListDto> concerts = concertService.getPopularConcerts(10);
        return Result.success(concerts);
    }

    /**
     * 上传演唱会海报（管理员权限）
     */
    @PostMapping("/upload-poster")
    @SaCheckRole("admin")
    public Result<FileUploadResponse> uploadPoster(@RequestParam("file") MultipartFile file) {
        try {
            FileUploadResponse resp = fileUploadService.uploadLayoutImage(file);
            return Result.success(resp);
        } catch (IllegalArgumentException e) {
            return Result.error(400, e.getMessage());
        } catch (java.io.IOException e) {
            return Result.error(500, e.getMessage() != null ? e.getMessage() : "文件上传失败");
        }
    }
    
    // ========== 请求对象 ==========
    
    /**
     * 创建演唱会请求
     */
    public static class CreateConcertRequest {
        @NotBlank(message = "演唱会名称不能为空")
        private String name;
        
        @NotNull(message = "场馆ID不能为空")
        private Integer venueId;
        
        @NotNull(message = "演出日期不能为空")
        @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
        private LocalDateTime date;
        
        private String description;
        private String posterImageUrl;
        
        @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
        private LocalDateTime saleStartTime;
        
        @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
        private LocalDateTime saleEndTime;
        
        private List<Integer> artistIds;
        private List<ConcertService.FareInfo> fareList;
        
        public String getName() {
            return name;
        }
        
        public void setName(String name) {
            this.name = name;
        }
        
        public Integer getVenueId() {
            return venueId;
        }
        
        public void setVenueId(Integer venueId) {
            this.venueId = venueId;
        }
        
        public LocalDateTime getDate() {
            return date;
        }
        
        public void setDate(LocalDateTime date) {
            this.date = date;
        }
        
        public String getDescription() {
            return description;
        }
        
        public void setDescription(String description) {
            this.description = description;
        }
        
        public String getPosterImageUrl() {
            return posterImageUrl;
        }
        
        public void setPosterImageUrl(String posterImageUrl) {
            this.posterImageUrl = posterImageUrl;
        }
        
        public LocalDateTime getSaleStartTime() {
            return saleStartTime;
        }
        
        public void setSaleStartTime(LocalDateTime saleStartTime) {
            this.saleStartTime = saleStartTime;
        }
        
        public LocalDateTime getSaleEndTime() {
            return saleEndTime;
        }
        
        public void setSaleEndTime(LocalDateTime saleEndTime) {
            this.saleEndTime = saleEndTime;
        }
        
        public List<Integer> getArtistIds() {
            return artistIds;
        }
        
        public void setArtistIds(List<Integer> artistIds) {
            this.artistIds = artistIds;
        }
        
        public List<ConcertService.FareInfo> getFareList() {
            return fareList;
        }
        
        public void setFareList(List<ConcertService.FareInfo> fareList) {
            this.fareList = fareList;
        }
    }
    
    /**
     * 更新演唱会请求
     */
    public static class UpdateConcertRequest {
        private String name;
        private Integer venueId;
        
        @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
        private LocalDateTime date;
        
        private String description;
        private String posterImageUrl;
        
        @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
        private LocalDateTime saleStartTime;
        
        @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
        private LocalDateTime saleEndTime;
        
        private Integer status;
        private List<Integer> artistIds;
        private List<ConcertService.FareInfo> fareList;
        
        public String getName() {
            return name;
        }
        
        public void setName(String name) {
            this.name = name;
        }
        
        public Integer getVenueId() {
            return venueId;
        }
        
        public void setVenueId(Integer venueId) {
            this.venueId = venueId;
        }
        
        public LocalDateTime getDate() {
            return date;
        }
        
        public void setDate(LocalDateTime date) {
            this.date = date;
        }
        
        public String getDescription() {
            return description;
        }
        
        public void setDescription(String description) {
            this.description = description;
        }
        
        public String getPosterImageUrl() {
            return posterImageUrl;
        }
        
        public void setPosterImageUrl(String posterImageUrl) {
            this.posterImageUrl = posterImageUrl;
        }
        
        public LocalDateTime getSaleStartTime() {
            return saleStartTime;
        }
        
        public void setSaleStartTime(LocalDateTime saleStartTime) {
            this.saleStartTime = saleStartTime;
        }
        
        public LocalDateTime getSaleEndTime() {
            return saleEndTime;
        }
        
        public void setSaleEndTime(LocalDateTime saleEndTime) {
            this.saleEndTime = saleEndTime;
        }
        
        public Integer getStatus() {
            return status;
        }
        
        public void setStatus(Integer status) {
            this.status = status;
        }
        
        public List<Integer> getArtistIds() {
            return artistIds;
        }
        
        public void setArtistIds(List<Integer> artistIds) {
            this.artistIds = artistIds;
        }
        
        public List<ConcertService.FareInfo> getFareList() {
            return fareList;
        }
        
        public void setFareList(List<ConcertService.FareInfo> fareList) {
            this.fareList = fareList;
        }
    }
}
