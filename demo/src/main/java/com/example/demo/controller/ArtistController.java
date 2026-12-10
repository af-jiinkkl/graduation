package com.example.demo.controller;

import cn.dev33.satoken.annotation.SaCheckRole;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.example.demo.common.Result;
import com.example.demo.entity.Artist;
import com.example.demo.dto.FileUploadResponse;
import com.example.demo.service.ArtistService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import javax.validation.constraints.NotBlank;

import com.alibaba.excel.EasyExcel;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.net.URLEncoder;
import java.util.List;

/**
 * 艺人控制器
 */
@RestController
@RequestMapping("/artists")
@Validated
public class ArtistController {
    
    @Autowired
    private ArtistService artistService;
    @Autowired
    private com.example.demo.service.FileUploadService fileUploadService;
    
    /**
     * 导出艺人列表
     */
    @GetMapping("/export")
    @SaCheckRole("admin")
    public void exportArtists(HttpServletResponse response) throws IOException {
        response.setContentType("application/vnd.ms-excel");
        response.setCharacterEncoding("utf-8");
        String fileName = URLEncoder.encode("艺人列表", "UTF-8");
        response.setHeader("Content-disposition", "attachment;filename=" + fileName + ".xlsx");
        
        List<Artist> artists = artistService.getAllArtists();
        EasyExcel.write(response.getOutputStream(), Artist.class).sheet("艺人").doWrite(artists);
    }
    
    /**
     * 创建艺人（管理员权限）
     */
    @PostMapping
    @SaCheckRole("admin")
    public Result<Artist> createArtist(@RequestBody CreateArtistRequest request) {
        Artist artist = artistService.createArtist(
            request.getName(),
            request.getBio(),
            request.getType(),
            request.getGenre(),
            request.getCountry(),
            request.getProfileImageUrl(),
            request.getHeaderImageUrl()
        );
        return Result.success(artist);
    }
    
    /**
     * 更新艺人信息（管理员权限）
     */
    @PutMapping("/{artistId}")
    @SaCheckRole("admin")
    public Result<Artist> updateArtist(
            @PathVariable Integer artistId,
            @RequestBody UpdateArtistRequest request) {
        Artist artist = artistService.updateArtist(
            artistId,
            request.getName(),
            request.getBio(),
            request.getType(),
            request.getGenre(),
            request.getCountry(),
            request.getProfileImageUrl(),
            request.getHeaderImageUrl()
        );
        return Result.success(artist);
    }
    
    /**
     * 删除艺人（管理员权限）
     */
    @DeleteMapping("/{artistId}")
    @SaCheckRole("admin")
    public Result<Void> deleteArtist(@PathVariable Integer artistId) {
        artistService.deleteArtist(artistId);
        return Result.success(null);
    }
    
    /**
     * 查询艺人列表
     */
    @GetMapping
    public Result<IPage<Artist>> getArtistList(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer size,
            @RequestParam(required = false) String genre) {
        IPage<Artist> artistList = artistService.getArtistList(page, size, genre);
        return Result.success(artistList);
    }
    
    /**
     * 查询艺人详情
     */
    @GetMapping("/{artistId}")
    public Result<Artist> getArtistDetail(@PathVariable Integer artistId) {
        Artist artist = artistService.getArtistDetail(artistId);
        return Result.success(artist);
    }
    
    /**
     * 按艺人名称搜索
     */
    @GetMapping("/search")
    public Result<IPage<Artist>> searchArtist(
            @RequestParam String name,
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer size) {
        IPage<Artist> artistList = artistService.searchArtistByName(name, page, size);
        return Result.success(artistList);
    }

    /**
     * 上传艺人头像（管理员权限）
     */
    @PostMapping("/upload-avatar")
    @SaCheckRole("admin")
    public Result<FileUploadResponse> uploadAvatar(@RequestParam("file") MultipartFile file) {
        try {
            FileUploadResponse resp = fileUploadService.uploadLayoutImage(file);
            return Result.success(resp);
        } catch (IllegalArgumentException e) {
            return Result.error(400, e.getMessage());
        } catch (java.io.IOException e) {
            return Result.error(500, e.getMessage() != null ? e.getMessage() : "文件上传失败");
        }
    }

    /**
     * 上传艺人封面图（管理员权限）
     */
    @PostMapping("/upload-header")
    @SaCheckRole("admin")
    public Result<FileUploadResponse> uploadHeader(@RequestParam("file") MultipartFile file) {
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
     * 创建艺人请求
     */
    public static class CreateArtistRequest {
        @NotBlank(message = "艺人名称不能为空")
        private String name;
        
        private String bio;
        private Integer type;
        private String genre;
        private String country;
        private String profileImageUrl;
        private String headerImageUrl;
        
        public String getName() {
            return name;
        }
        
        public void setName(String name) {
            this.name = name;
        }
        
        public String getBio() {
            return bio;
        }
        
        public void setBio(String bio) {
            this.bio = bio;
        }
        
        public Integer getType() {
            return type;
        }
        
        public void setType(Integer type) {
            this.type = type;
        }
        
        public String getGenre() {
            return genre;
        }
        
        public void setGenre(String genre) {
            this.genre = genre;
        }
        
        public String getCountry() {
            return country;
        }
        
        public void setCountry(String country) {
            this.country = country;
        }
        
        public String getProfileImageUrl() {
            return profileImageUrl;
        }
        
        public void setProfileImageUrl(String profileImageUrl) {
            this.profileImageUrl = profileImageUrl;
        }
        
        public String getHeaderImageUrl() {
            return headerImageUrl;
        }
        
        public void setHeaderImageUrl(String headerImageUrl) {
            this.headerImageUrl = headerImageUrl;
        }
    }
    
    /**
     * 更新艺人请求
     */
    public static class UpdateArtistRequest {
        private String name;
        private String bio;
        private Integer type;
        private String genre;
        private String country;
        private String profileImageUrl;
        private String headerImageUrl;
        
        public String getName() {
            return name;
        }
        
        public void setName(String name) {
            this.name = name;
        }
        
        public String getBio() {
            return bio;
        }
        
        public void setBio(String bio) {
            this.bio = bio;
        }
        
        public Integer getType() {
            return type;
        }
        
        public void setType(Integer type) {
            this.type = type;
        }
        
        public String getGenre() {
            return genre;
        }
        
        public void setGenre(String genre) {
            this.genre = genre;
        }
        
        public String getCountry() {
            return country;
        }
        
        public void setCountry(String country) {
            this.country = country;
        }
        
        public String getProfileImageUrl() {
            return profileImageUrl;
        }
        
        public void setProfileImageUrl(String profileImageUrl) {
            this.profileImageUrl = profileImageUrl;
        }
        
        public String getHeaderImageUrl() {
            return headerImageUrl;
        }
        
        public void setHeaderImageUrl(String headerImageUrl) {
            this.headerImageUrl = headerImageUrl;
        }
    }
}
