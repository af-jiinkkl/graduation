package com.example.demo.controller;

import cn.dev33.satoken.annotation.SaCheckLogin;
import cn.dev33.satoken.annotation.SaCheckRole;
import cn.dev33.satoken.stp.StpUtil;
import com.example.demo.common.Result;
import com.example.demo.dto.FileUploadResponse;
import com.example.demo.entity.User;
import com.example.demo.service.FileUploadService;
import com.example.demo.service.UserService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import javax.validation.constraints.Email;
import javax.validation.constraints.NotBlank;

import com.alibaba.excel.EasyExcel;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.net.URLEncoder;

/**
 * 用户控制器
 */
@Api(tags = "用户管理")
@RestController
@RequestMapping("/users")
@Validated
public class UserController {
    
    @Autowired
    private UserService userService;
    @Autowired
    private FileUploadService fileUploadService;
    
    /**
     * 导出用户列表
     */
    @GetMapping("/export")
    @SaCheckRole("admin")
    public void exportUsers(HttpServletResponse response) throws IOException {
        response.setContentType("application/vnd.ms-excel");
        response.setCharacterEncoding("utf-8");
        String fileName = URLEncoder.encode("用户列表", "UTF-8");
        response.setHeader("Content-disposition", "attachment;filename=" + fileName + ".xlsx");
        
        java.util.List<User> users = userService.getAllUsers();
        // 清除密码
        users.forEach(user -> user.setPassword(null));
        
        EasyExcel.write(response.getOutputStream(), User.class).sheet("用户").doWrite(users);
    }
    
    /**
     * 获取所有用户列表（管理员）
     */
    @ApiOperation("获取所有用户列表")
    @GetMapping
    @SaCheckRole("admin")
    public Result<java.util.List<User>> getAllUsers() {
        java.util.List<User> users = userService.getAllUsers();
        // 清除密码信息
        users.forEach(user -> user.setPassword(null));
        return Result.success(users);
    }
    
    /**
     * 更新用户状态（管理员）
     */
    @ApiOperation("更新用户状态")
    @PutMapping("/{userId}/status")
    @SaCheckRole("admin")
    public Result<Void> updateUserStatus(
            @ApiParam(value = "用户ID", required = true) @PathVariable Integer userId,
            @RequestBody UpdateStatusRequest request) {
        userService.updateUserStatus(userId, request.getStatus());
        return Result.success(null);
    }
    
    /**
     * 更新用户角色（管理员）
     */
    @ApiOperation("更新用户角色")
    @PutMapping("/{userId}/role")
    @SaCheckRole("admin")
    public Result<Void> updateUserRole(
            @ApiParam(value = "用户ID", required = true) @PathVariable Integer userId,
            @RequestBody UpdateRoleRequest request) {
        userService.updateUserRole(userId, request.getRole());
        return Result.success(null);
    }
    
    /**
     * 用户注册
     */
    @ApiOperation("用户注册")
    @PostMapping("/register")
    public Result<User> register(@RequestBody RegisterRequest request) {
        User user = userService.register(
            request.getAccount(),
            request.getPassword(),
            request.getMobile(),
            request.getEmail()
        );
        user.setPassword(null);
        return Result.success(user);
    }
    
    /**
     * 用户登录
     */
    @ApiOperation("用户登录")
    @PostMapping("/login")
    public Result<LoginResponse> login(@RequestBody LoginRequest request) {
        String token = userService.login(request.getAccount(), request.getPassword());
        
        Integer userId = StpUtil.getLoginIdAsInt();
        User user = userService.getUserInfo(userId);
        
        LoginResponse response = new LoginResponse();
        response.setToken(token);
        response.setUser(user);
        
        return Result.success(response);
    }
    
    /**
     * 获取用户信息
     */
    @ApiOperation("获取用户信息")
    @GetMapping("/{userId}")
    @SaCheckLogin
    public Result<User> getUserInfo(
            @ApiParam(value = "用户ID", required = true) @PathVariable("userId") Integer userId) {
        User user = userService.getUserInfo(userId);
        return Result.success(user);
    }
    
    /**
     * 更新用户信息
     */
    @ApiOperation("更新用户信息")
    @PutMapping("/{userId}")
    @SaCheckLogin
    public Result<User> updateUserInfo(
            @ApiParam(value = "用户ID", required = true) @PathVariable("userId") Integer userId,
            @RequestBody UpdateUserRequest request) {
        
        Integer loginUserId = StpUtil.getLoginIdAsInt();
        if (!loginUserId.equals(userId)) {
            return Result.error(403, "无权限修改其他用户信息");
        }
        
        User user = userService.updateUserInfo(
            userId,
            request.getMobile(),
            request.getEmail(),
            request.getAvatar()
        );
        
        return Result.success(user);
    }

    @ApiOperation("上传用户头像")
    @PostMapping("/{userId}/avatar")
    @SaCheckLogin
    public Result<FileUploadResponse> uploadAvatar(
            @ApiParam(value = "用户ID", required = true) @PathVariable("userId") Integer userId,
            @RequestParam("file") MultipartFile file) {
        Integer loginUserId = StpUtil.getLoginIdAsInt();
        if (!loginUserId.equals(userId)) {
            return Result.error(403, "无权限修改其他用户头像");
        }
        try {
            FileUploadResponse uploadResponse = fileUploadService.uploadLayoutImage(file);
            userService.updateUserInfo(userId, null, null, uploadResponse.getUrl());
            return Result.success(uploadResponse);
        } catch (IllegalArgumentException e) {
            return Result.error(400, e.getMessage());
        } catch (java.io.IOException e) {
            return Result.error(500, e.getMessage() != null ? e.getMessage() : "头像上传失败");
        }
    }
    
    /**
     * 修改密码
     */
    @ApiOperation("修改密码")
    @PostMapping("/{userId}/password")
    @SaCheckLogin
    public Result<Void> changePassword(
            @ApiParam(value = "用户ID", required = true) @PathVariable("userId") Integer userId,
            @RequestBody ChangePasswordRequest request) {
        
        Integer loginUserId = StpUtil.getLoginIdAsInt();
        if (!loginUserId.equals(userId)) {
            return Result.error(403, "无权限修改其他用户密码");
        }
        
        userService.changePassword(userId, request.getOldPassword(), request.getNewPassword());
        
        return Result.success(null);
    }
    
    /**
     * 用户登出
     */
    @ApiOperation("用户登出")
    @PostMapping("/logout")
    @SaCheckLogin
    public Result<Void> logout() {
        StpUtil.logout();
        return Result.success(null);
    }
    
    // ========== 请求和响应对象 ==========
    
    public static class RegisterRequest {
        @NotBlank(message = "账号不能为空")
        private String account;
        
        @NotBlank(message = "密码不能为空")
        private String password;
        
        private String mobile;
        
        @Email(message = "邮箱格式不正确")
        private String email;
        
        public String getAccount() {
            return account;
        }
        
        public void setAccount(String account) {
            this.account = account;
        }
        
        public String getPassword() {
            return password;
        }
        
        public void setPassword(String password) {
            this.password = password;
        }
        
        public String getMobile() {
            return mobile;
        }
        
        public void setMobile(String mobile) {
            this.mobile = mobile;
        }
        
        public String getEmail() {
            return email;
        }
        
        public void setEmail(String email) {
            this.email = email;
        }
    }
    
    public static class LoginRequest {
        @NotBlank(message = "账号不能为空")
        private String account;
        
        @NotBlank(message = "密码不能为空")
        private String password;
        
        public String getAccount() {
            return account;
        }
        
        public void setAccount(String account) {
            this.account = account;
        }
        
        public String getPassword() {
            return password;
        }
        
        public void setPassword(String password) {
            this.password = password;
        }
    }
    
    public static class LoginResponse {
        private String token;
        private User user;
        
        public String getToken() {
            return token;
        }
        
        public void setToken(String token) {
            this.token = token;
        }
        
        public User getUser() {
            return user;
        }
        
        public void setUser(User user) {
            this.user = user;
        }
    }
    
    public static class UpdateUserRequest {
        private String mobile;
        
        @Email(message = "邮箱格式不正确")
        private String email;
        
        private String avatar;
        
        public String getMobile() {
            return mobile;
        }
        
        public void setMobile(String mobile) {
            this.mobile = mobile;
        }
        
        public String getEmail() {
            return email;
        }
        
        public void setEmail(String email) {
            this.email = email;
        }
        
        public String getAvatar() {
            return avatar;
        }
        
        public void setAvatar(String avatar) {
            this.avatar = avatar;
        }
    }
    
    public static class ChangePasswordRequest {
        @NotBlank(message = "旧密码不能为空")
        private String oldPassword;
        
        @NotBlank(message = "新密码不能为空")
        private String newPassword;
        
        public String getOldPassword() {
            return oldPassword;
        }
        
        public void setOldPassword(String oldPassword) {
            this.oldPassword = oldPassword;
        }
        
        public String getNewPassword() {
            return newPassword;
        }
        
        public void setNewPassword(String newPassword) {
            this.newPassword = newPassword;
        }
    }
    
    public static class UpdateStatusRequest {
        private Integer status;
        
        public Integer getStatus() {
            return status;
        }
        
        public void setStatus(Integer status) {
            this.status = status;
        }
    }
    
    public static class UpdateRoleRequest {
        private Integer role;
        
        public Integer getRole() {
            return role;
        }
        
        public void setRole(Integer role) {
            this.role = role;
        }
    }
}
