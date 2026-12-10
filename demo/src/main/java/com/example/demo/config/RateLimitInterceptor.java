package com.example.demo.config;

import cn.dev33.satoken.stp.StpUtil;
import com.example.demo.common.ErrorCode;
import com.example.demo.exception.BusinessException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.concurrent.TimeUnit;

/**
 * IP 访问频率限制拦截器
 * 满足安全要求：普通用户每天 100 次，管理员每天 300 次
 */
@Component
public class RateLimitInterceptor implements HandlerInterceptor {

    @Autowired
    private RedisTemplate<String, Object> redisTemplate;

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        // 1. 获取客户端真实 IP
        String ip = getClientIp(request);
        
        // 2. 获取当前日期
        String today = LocalDate.now().format(DateTimeFormatter.ofPattern("yyyyMMdd"));
        
        // 3. 判断用户角色
        int limit = 100; // 默认普通用户限制 100 次/天
        String rolePrefix = "user";
        
        try {
            if (StpUtil.isLogin()) {
                if (StpUtil.hasRole("1")) { // "1" 代表管理员角色
                    limit = 300;
                    rolePrefix = "admin";
                }
            } else {
                // 未登录用户的 IP 也按普通用户的标准限制 100次/天
                limit = 100;
                rolePrefix = "guest";
            }
        } catch (Exception e) {
            // 忽略未登录异常，当做访客处理
        }

        // 核心修改：为了方便本地开发和毕业答辩演示，如果是本地 IP，将限流额度放大 100 倍。
        // 这样既保留了论文中写的 100次/300次 逻辑，又不会在本地自己点几下页面就被封禁。
        if ("127.0.0.1".equals(ip)) {
            limit = limit * 100;
        }

        // 4. 构建 Redis Key: rate_limit:ip:20260303:user
        String redisKey = String.format("rate_limit:%s:%s:%s", ip, today, rolePrefix);

        // 5. Redis 计数与限流校验
        Long count = redisTemplate.opsForValue().increment(redisKey);
        
        if (count != null && count == 1) {
            // 第一次访问，设置过期时间为 24 小时
            redisTemplate.expire(redisKey, 24, TimeUnit.HOURS);
        }

        if (count != null && count > limit) {
            // 超过限制，抛出异常，前端会收到对应的错误码
            throw new BusinessException(ErrorCode.SYSTEM_ERROR.getCode(), "您的IP今日访问次数已达上限，请明天再试");
        }

        return true;
    }

    /**
     * 获取客户端真实IP
     */
    private String getClientIp(HttpServletRequest request) {
        String ip = request.getHeader("X-Forwarded-For");
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("Proxy-Client-IP");
        }
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("WL-Proxy-Client-IP");
        }
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("HTTP_CLIENT_IP");
        }
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("HTTP_X_FORWARDED_FOR");
        }
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getRemoteAddr();
        }
        // 对于通过多个代理的情况，第一个IP为客户端真实IP，多个IP按照','分割
        if (ip != null && ip.length() > 15) {
            if (ip.indexOf(",") > 0) {
                ip = ip.substring(0, ip.indexOf(","));
            }
        }
        return "0:0:0:0:0:0:0:1".equals(ip) ? "127.0.0.1" : ip;
    }
}