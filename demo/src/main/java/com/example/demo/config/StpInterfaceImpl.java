package com.example.demo.config;

import cn.dev33.satoken.stp.StpInterface;
import com.example.demo.entity.User;
import com.example.demo.mapper.UserMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

/**
 * Sa-Token 权限认证接口实现
 */
@Component
public class StpInterfaceImpl implements StpInterface {
    
    @Autowired
    private UserMapper userMapper;
    
    /**
     * 返回指定用户拥有的权限列表
     */
    @Override
    public List<String> getPermissionList(Object loginId, String loginType) {
        // 本系统暂不使用权限功能，返回空列表
        return new ArrayList<>();
    }
    
    /**
     * 返回指定用户拥有的角色列表
     */
    @Override
    public List<String> getRoleList(Object loginId, String loginType) {
        List<String> roles = new ArrayList<>();
        
        try {
            // 根据用户ID查询用户信息
            Integer userId = Integer.parseInt(loginId.toString());
            User user = userMapper.selectById(userId);
            
            if (user != null && user.getRole() != null) {
                // role = 1 管理员，3 核销员，其余为普通用户
                if (user.getRole() == 1) {
                    roles.add("admin");
                } else if (user.getRole() == 3) {
                    roles.add("verifier");
                } else {
                    roles.add("user");
                }
            }
        } catch (Exception e) {
            // 查询失败，返回空角色列表
            e.printStackTrace();
        }
        
        return roles;
    }
}
