package com.drone.config;
//配置Web MVC框架，实现CORS跨域支持和请求拦截功能。 
//跨域是指浏览器出于安全考虑，限制从一个源（域名、协议、端口）加载的网页去请求另一个源的资源。通过配置CORS，允许前端应用访问后端API接口。
import com.drone.interceptor.AuthenticationInterceptor;
import com.drone.interceptor.RequestLogInterceptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * Web MVC配置类（前后端分离模式）
 */
@Configuration
public class WebMvcConfig implements WebMvcConfigurer {

    @Autowired
    private RequestLogInterceptor requestLogInterceptor;

    @Autowired
    private AuthenticationInterceptor authenticationInterceptor;

    /**
     * 配置CORS跨域支持 ，CORS = 跨域资源共享。
     */
    @Override
    public void addCorsMappings(CorsRegistry registry) {
        registry.addMapping("/**") // 对所有路径生效。
                .allowedOrigins("*") // 允许任何来源。
                .allowedMethods("GET", "POST", "PUT", "DELETE", "OPTIONS") //允许的 HTTP 方法。
                .allowedHeaders("*") // 允许任何请求头
                .maxAge(3600); // 预检请求的缓存时间，单位秒。
    }

    /**
     * 配置拦截器
     */
    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(requestLogInterceptor) //记录请求日志。
                .addPathPatterns("/**")
                .excludePathPatterns("/static/**");

        registry.addInterceptor(authenticationInterceptor) //认证拦截器，检查用户是否已登录。
                .addPathPatterns("/**")
                .excludePathPatterns(
                        "/doLogin",
                        "/logout",
                        "/error",
                        "/api/**",
                        "/static/**",
                        "/favicon.ico"
                );
    }
}