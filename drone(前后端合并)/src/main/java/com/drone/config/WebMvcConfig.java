package com.drone.config;
//配置Spring MVC框架，包括拦截器、视图解析器和静态资源处理等。
import com.drone.interceptor.AuthenticationInterceptor;
import com.drone.interceptor.RequestLogInterceptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.ViewControllerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * Web MVC配置类
 */
@Configuration
public class WebMvcConfig implements WebMvcConfigurer {//实现WebMvcConfigurer接口，重写相关方法进行配置。

    @Autowired
    private RequestLogInterceptor requestLogInterceptor;

    @Autowired
    private AuthenticationInterceptor authenticationInterceptor;

    /**
     * 配置拦截器
     */
    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        // 请求日志拦截器 - 拦截所有请求
        registry.addInterceptor(requestLogInterceptor)
                .addPathPatterns("/**")
                .excludePathPatterns("/static/**", "/css/**", "/js/**", "/images/**", "/fonts/**");

        // 认证拦截器 - 拦截需要登录的请求
        registry.addInterceptor(authenticationInterceptor)
                .addPathPatterns("/**")
                .excludePathPatterns(
                        "/login",
                        "/doLogin",
                        "/logout",
                        "/error",
                        "/static/**",
                        "/css/**",
                        "/js/**",
                        "/images/**",
                        "/fonts/**",
                        "/webjars/**",
                        "/favicon.ico"
                );
    }

    /**
     * 配置视图控制器
     */
    @Override
    public void addViewControllers(ViewControllerRegistry registry) {
        // 默认首页重定向到无人机列表
        registry.addRedirectViewController("/", "/drone/list");
    }

    /**
     * 配置静态资源
     */
    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        registry.addResourceHandler("/static/**")
                .addResourceLocations("classpath:/static/"); // /static/路径映射到classpath:/static/目录下的资源。
    }
}
