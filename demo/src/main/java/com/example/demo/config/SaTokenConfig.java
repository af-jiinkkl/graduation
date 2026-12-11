package com.example.demo.config;

import cn.dev33.satoken.interceptor.SaInterceptor;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * Sa-Token 配置
 *
 * <p>注册 SaInterceptor 后，控制器上的 @SaCheckLogin、@SaCheckRole、@SaCheckPermission
 * 等注解才会真正生效。缺少该拦截器时注解全部失效，普通用户可访问管理端接口。</p>
 *
 * <p>这里只启用注解校验，不做全局登录校验，未加注解的公开接口（演出列表、详情、天气等）
 * 保持匿名可访问。</p>
 */
@Configuration
public class SaTokenConfig implements WebMvcConfigurer {

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(new SaInterceptor()).addPathPatterns("/**");
    }
}
