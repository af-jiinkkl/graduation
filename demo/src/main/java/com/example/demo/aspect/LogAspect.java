package com.example.demo.aspect;

import cn.dev33.satoken.stp.StpUtil;
import com.example.demo.entity.OperationLog;
import com.example.demo.mapper.OperationLogMapper;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Pointcut;
import org.aspectj.lang.reflect.MethodSignature;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;
import org.springframework.web.multipart.MultipartFile;

import javax.servlet.ServletRequest;
import javax.servlet.ServletResponse;
import javax.servlet.http.HttpServletRequest;
import java.time.LocalDateTime;

/**
 * 操作日志切面
 */
@Aspect
@Component
public class LogAspect {
    
    private static final Logger logger = LoggerFactory.getLogger(LogAspect.class);
    
    @Autowired
    private OperationLogMapper operationLogMapper;
    
    @Autowired
    private ObjectMapper objectMapper;
    
    /**
     * 定义切点：拦截所有 Controller 层的方法
     */
    @Pointcut("execution(* com.example.demo.controller..*.*(..))")
    public void controllerPointcut() {
    }
    
    /**
     * 环绕通知：记录操作日志
     */
    @Around("controllerPointcut()")
    public Object around(ProceedingJoinPoint joinPoint) throws Throwable {
        long startTime = System.currentTimeMillis();
        
        // 获取请求信息
        ServletRequestAttributes attributes = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
        HttpServletRequest request = attributes != null ? attributes.getRequest() : null;
        
        // 创建操作日志对象
        OperationLog operationLog = new OperationLog();
        operationLog.setOperationTime(LocalDateTime.now());
        
        // 获取用户信息
        try {
            if (StpUtil.isLogin()) {
                operationLog.setUserId(StpUtil.getLoginIdAsInt());
            }
        } catch (Exception e) {
            // 未登录或获取用户信息失败
            operationLog.setUserId(null);
        }
        
        // 获取方法信息
        MethodSignature signature = (MethodSignature) joinPoint.getSignature();
        String className = joinPoint.getTarget().getClass().getName();
        String methodName = signature.getName();
        operationLog.setMethod(className + "." + methodName);
        
        // 获取操作类型
        String operationType = determineOperationType(className, methodName);
        operationLog.setOperationType(operationType);
        
        // 获取请求参数（跳过 Servlet 对象，避免序列化响应导致 getWriter 被提前调用）
        try {
            Object[] args = joinPoint.getArgs();
            Object[] safeArgs = new Object[args.length];
            for (int i = 0; i < args.length; i++) {
                Object arg = args[i];
                if (arg instanceof ServletRequest || arg instanceof ServletResponse
                        || arg instanceof MultipartFile) {
                    safeArgs[i] = "[" + arg.getClass().getSimpleName() + "]";
                } else {
                    safeArgs[i] = arg;
                }
            }
            String params = objectMapper.writeValueAsString(safeArgs);
            // 脱敏密码字段，避免明文写入操作日志
            params = params.replaceAll("\"([a-zA-Z]*[Pp]assword)\"\\s*:\\s*\"[^\"]*\"", "\"$1\":\"***\"");
            // 限制参数长度
            if (params.length() > 500) {
                params = params.substring(0, 500) + "...";
            }
            operationLog.setParams(params);
        } catch (Exception e) {
            operationLog.setParams("参数序列化失败");
        }
        
        // 获取IP地址
        if (request != null) {
            operationLog.setIpAddress(getIpAddress(request));
        }
        
        // 执行目标方法
        Object result = null;
        try {
            result = joinPoint.proceed();
            operationLog.setResult("SUCCESS");
        } catch (Exception e) {
            operationLog.setResult("FAIL");
            operationLog.setErrorMsg(e.getMessage());
            throw e;
        } finally {
            // 计算执行时长
            long endTime = System.currentTimeMillis();
            operationLog.setDuration(endTime - startTime);
            
            // 异步保存日志（避免影响业务性能）
            saveLogAsync(operationLog);
        }
        
        return result;
    }
    
    /**
     * 根据类名和方法名判断操作类型
     */
    private String determineOperationType(String className, String methodName) {
        if (className.contains("UserController") && methodName.contains("login")) {
            return "LOGIN";
        } else if (className.contains("OrderController")) {
            return "ORDER";
        } else if (className.contains("PaymentController")) {
            return "PAYMENT";
        } else if (className.contains("ConcertController") || 
                   className.contains("ArtistController") || 
                   className.contains("VenueController")) {
            return "ADMIN";
        } else {
            return "OTHER";
        }
    }
    
    /**
     * 获取客户端IP地址
     */
    private String getIpAddress(HttpServletRequest request) {
        String ip = request.getHeader("X-Forwarded-For");
        if (ip == null || ip.length() == 0 || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("Proxy-Client-IP");
        }
        if (ip == null || ip.length() == 0 || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("WL-Proxy-Client-IP");
        }
        if (ip == null || ip.length() == 0 || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("X-Real-IP");
        }
        if (ip == null || ip.length() == 0 || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getRemoteAddr();
        }
        
        // 对于通过多个代理的情况，第一个IP为客户端真实IP，多个IP按照','分割
        if (ip != null && ip.length() > 15) { // "***.***.***.***".length() = 15
            if (ip.indexOf(",") > 0) {
                ip = ip.substring(0, ip.indexOf(","));
            }
        }
        
        // 处理 IPv6 的 localhost
        if ("0:0:0:0:0:0:0:1".equals(ip)) {
            ip = "127.0.0.1";
        }
        
        return ip;
    }
    
    /**
     * 异步保存日志
     */
    private void saveLogAsync(OperationLog operationLog) {
        try {
            operationLogMapper.insert(operationLog);
        } catch (Exception e) {
            logger.error("保存操作日志失败", e);
        }
    }
}
