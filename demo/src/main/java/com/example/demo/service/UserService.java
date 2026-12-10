package com.example.demo.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.example.demo.entity.User;

/**
 * 用户服务接口
 */
public interface UserService extends IService<User> {
    
    /**
     * 用户注册
     * @param account 账号
     * @param password 密码
     * @param mobile 手机号
     * @param email 邮箱
     * @return 注册成功的用户
     */
    User register(String account, String password, String mobile, String email);
    
    /**
     * 用户登录
     * @param account 账号
     * @param password 密码
     * @return SA-Token 令牌
     */
    String login(String account, String password);
    
    /**
     * 根据用户ID获取用户信息
     * @param userId 用户ID
     * @return 用户信息
     */
    User getUserInfo(Integer userId);
    
    /**
     * 更新用户信息
     * @param userId 用户ID
     * @param mobile 手机号
     * @param email 邮箱
     * @param avatar 头像
     * @return 更新后的用户信息
     */
    User updateUserInfo(Integer userId, String mobile, String email, String avatar);
    
    /**
     * 修改密码
     * @param userId 用户ID
     * @param oldPassword 旧密码
     * @param newPassword 新密码
     */
    void changePassword(Integer userId, String oldPassword, String newPassword);
    
    /**
     * 获取所有用户列表（管理员）
     * @return 所有用户列表
     */
    java.util.List<User> getAllUsers();
    
    /**
     * 更新用户状态（管理员）
     * @param userId 用户ID
     * @param status 状态
     */
    void updateUserStatus(Integer userId, Integer status);
    
    /**
     * 更新用户角色（管理员）
     * @param userId 用户ID
     * @param role 角色
     */
    void updateUserRole(Integer userId, Integer role);
}
