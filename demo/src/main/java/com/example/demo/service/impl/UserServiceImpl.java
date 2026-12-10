package com.example.demo.service.impl;

import cn.dev33.satoken.stp.StpUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.example.demo.common.ErrorCode;
import com.example.demo.entity.User;
import com.example.demo.exception.BusinessException;
import com.example.demo.mapper.UserMapper;
import com.example.demo.service.UserService;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 用户服务实现类
 */
@Service
public class UserServiceImpl extends ServiceImpl<UserMapper, User> implements UserService {

    private static final BCryptPasswordEncoder PASSWORD_ENCODER = new BCryptPasswordEncoder();
    private static final String BCRYPT_PREFIX = "$2";

    /**
     * 校验密码：支持 BCrypt 密文，同时兼容历史明文密码
     */
    private boolean matchesPassword(String rawPassword, String storedPassword) {
        if (rawPassword == null || storedPassword == null) {
            return false;
        }
        if (storedPassword.startsWith(BCRYPT_PREFIX)) {
            return PASSWORD_ENCODER.matches(rawPassword, storedPassword);
        }
        return rawPassword.equals(storedPassword);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public User register(String account, String password, String mobile, String email) {
        LambdaQueryWrapper<User> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(User::getAccount, account);
        User existUser = this.getOne(queryWrapper);
        
        if (existUser != null) {
            throw new BusinessException(ErrorCode.USER_ALREADY_EXISTS);
        }
        
        User user = new User();
        user.setAccount(account);
        user.setPassword(PASSWORD_ENCODER.encode(password));
        user.setMobile(mobile);
        user.setEmail(email);
        user.setStatus(1);
        user.setRole(2);
        user.setCreateTime(LocalDateTime.now());
        user.setUpdateTime(LocalDateTime.now());
        
        this.save(user);
        
        return user;
    }
    
    @Override
    public String login(String account, String password) {
        LambdaQueryWrapper<User> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(User::getAccount, account);
        User user = this.getOne(queryWrapper);
        
        if (user == null) {
            throw new BusinessException(ErrorCode.USER_NOT_FOUND);
        }

        // 禁用账号不允许登录
        if (user.getStatus() == null || user.getStatus() != 1) {
            throw new BusinessException(ErrorCode.USER_DISABLED);
        }

        if (!matchesPassword(password, user.getPassword())) {
            throw new BusinessException(ErrorCode.PASSWORD_ERROR);
        }

        // 历史明文密码首次登录时自动升级为 BCrypt
        if (user.getPassword() != null && !user.getPassword().startsWith(BCRYPT_PREFIX)) {
            user.setPassword(PASSWORD_ENCODER.encode(password));
            user.setUpdateTime(LocalDateTime.now());
            this.updateById(user);
        }

        StpUtil.login(user.getId());
        return StpUtil.getTokenValue();
    }
    
    @Override
    public User getUserInfo(Integer userId) {
        User user = this.getById(userId);
        if (user == null) {
            throw new BusinessException(ErrorCode.USER_NOT_FOUND);
        }
        
        // 隐藏密码
        user.setPassword(null);
        
        // 判断是否是查询本人信息。如果不是本人查询（例如管理员查询），则对手机号进行脱敏
        // 假设通过 StpUtil.getLoginIdAsInt() 可以获取当前登录用户的 ID
        try {
            int currentLoginId = StpUtil.getLoginIdAsInt();
            if (currentLoginId != userId) {
                String mobile = user.getMobile();
                if (mobile != null && mobile.length() == 11) {
                    // 脱敏处理：保留前3位和后4位，中间4位替换为*
                    user.setMobile(mobile.replaceAll("(\\d{3})\\d{4}(\\d{4})", "$1****$2"));
                }
            }
        } catch (Exception e) {
            // 如果获取不到登录状态，或者出现异常，默认进行脱敏以保证安全
            String mobile = user.getMobile();
            if (mobile != null && mobile.length() == 11) {
                user.setMobile(mobile.replaceAll("(\\d{3})\\d{4}(\\d{4})", "$1****$2"));
            }
        }
        
        return user;
    }
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public User updateUserInfo(Integer userId, String mobile, String email, String avatar) {
        User user = this.getById(userId);
        if (user == null) {
            throw new BusinessException(ErrorCode.USER_NOT_FOUND);
        }
        
        if (mobile != null && !mobile.isEmpty()) {
            user.setMobile(mobile);
        }
        if (email != null && !email.isEmpty()) {
            user.setEmail(email);
        }
        if (avatar != null && !avatar.isEmpty()) {
            user.setAvatar(avatar);
        }
        
        user.setUpdateTime(LocalDateTime.now());
        this.updateById(user);
        
        user.setPassword(null);
        
        return user;
    }
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void changePassword(Integer userId, String oldPassword, String newPassword) {
        User user = this.getById(userId);
        if (user == null) {
            throw new BusinessException(ErrorCode.USER_NOT_FOUND);
        }
        
        if (!matchesPassword(oldPassword, user.getPassword())) {
            throw new BusinessException(ErrorCode.OLD_PASSWORD_ERROR);
        }

        user.setPassword(PASSWORD_ENCODER.encode(newPassword));
        user.setUpdateTime(LocalDateTime.now());
        this.updateById(user);
    }
    
    @Override
    public List<User> getAllUsers() {
        List<User> userList = this.list();
        // 对敏感信息进行脱敏处理，不向前端暴露密码，隐藏手机号中间四位
        if (userList != null && !userList.isEmpty()) {
            for (User user : userList) {
                user.setPassword(null);
                String mobile = user.getMobile();
                if (mobile != null && mobile.length() == 11) {
                    // 脱敏处理：保留前3位和后4位，中间4位替换为*
                    user.setMobile(mobile.replaceAll("(\\d{3})\\d{4}(\\d{4})", "$1****$2"));
                }
            }
        }
        return userList;
    }
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateUserStatus(Integer userId, Integer status) {
        User user = this.getById(userId);
        if (user == null) {
            throw new BusinessException(ErrorCode.USER_NOT_FOUND);
        }
        
        user.setStatus(status);
        user.setUpdateTime(LocalDateTime.now());
        this.updateById(user);
    }
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateUserRole(Integer userId, Integer role) {
        User user = this.getById(userId);
        if (user == null) {
            throw new BusinessException(ErrorCode.USER_NOT_FOUND);
        }
        
        user.setRole(role);
        user.setUpdateTime(LocalDateTime.now());
        this.updateById(user);
    }
}
