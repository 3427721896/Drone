package com.drone.config;
//配置Shiro框架，实现用户认证和授权功能。
import com.drone.shiro.UserRealm;
import org.apache.shiro.mgt.SecurityManager;
import org.apache.shiro.spring.security.interceptor.AuthorizationAttributeSourceAdvisor;
import org.apache.shiro.spring.web.ShiroFilterFactoryBean;
import org.apache.shiro.web.mgt.CookieRememberMeManager;
import org.apache.shiro.web.mgt.DefaultWebSecurityManager;
import org.apache.shiro.web.servlet.SimpleCookie;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import javax.servlet.Filter;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Shiro配置类（前后端分离模式）
 */
@Configuration
public class ShiroConfig {

    /**
     * Shiro过滤器工厂 ， 定义 URL 访问规则（哪些路径需要认证，哪些可以匿名访问）。
     */
    @Bean
    public ShiroFilterFactoryBean shiroFilterFactoryBean(SecurityManager securityManager) {
        ShiroFilterFactoryBean shiroFilterFactoryBean = new ShiroFilterFactoryBean();
        shiroFilterFactoryBean.setSecurityManager(securityManager);
        
        shiroFilterFactoryBean.setLoginUrl("/doLogin");
        shiroFilterFactoryBean.setUnauthorizedUrl("/error");
        
        Map<String, String> filterChainDefinitionMap = new LinkedHashMap<>();
        
        filterChainDefinitionMap.put("/doLogin", "anon"); //匿名可访问，即登录接口不需要登录。
        filterChainDefinitionMap.put("/api/**", "anon");  //所有 API 接口匿名可访问。
        filterChainDefinitionMap.put("/static/**", "anon"); //静态资源匿名可访问。
        filterChainDefinitionMap.put("/favicon.ico", "anon"); //网站图标匿名可访问。
        
        filterChainDefinitionMap.put("/**", "authc"); //其余所有路径都需要认证后才能访问。
        
        shiroFilterFactoryBean.setFilterChainDefinitionMap(filterChainDefinitionMap);
        
        return shiroFilterFactoryBean;
    }

    /**
     * 安全管理器 ， 配置Shiro的核心组件，关联自定义的Realm和记住我管理器。
     */
    @Bean
    public SecurityManager securityManager(UserRealm userRealm) {
        DefaultWebSecurityManager securityManager = new DefaultWebSecurityManager();
        securityManager.setRealm(userRealm);
        securityManager.setRememberMeManager(rememberMeManager());
        return securityManager;
    }

    /**
     * 记住我管理器 ，实让用户关闭浏览器后再次访问时无需重新登录。
     */
    @Bean
    public CookieRememberMeManager rememberMeManager() {
        CookieRememberMeManager cookieRememberMeManager = new CookieRememberMeManager();
        cookieRememberMeManager.setCookie(rememberMeCookie());
        // 加密密钥。
        cookieRememberMeManager.setCipherKey(java.util.Base64.getDecoder().decode("4AvVhmFLUs0KTA3Kprsdag=="));
        return cookieRememberMeManager;
    }

    /**
     * 记住我Cookie ， 记住我"的 Cookie 配置，有效期 7 天。
     */
    @Bean
    public SimpleCookie rememberMeCookie() {
        SimpleCookie cookie = new SimpleCookie("rememberMe");
        cookie.setMaxAge(7 * 24 * 60 * 60);
        cookie.setHttpOnly(true); // 仅允许服务器访问Cookie。
        return cookie;
    }

    /**
     * 开启Shiro注解支持  
     */
    @Bean
    public AuthorizationAttributeSourceAdvisor authorizationAttributeSourceAdvisor(SecurityManager securityManager) {
        AuthorizationAttributeSourceAdvisor advisor = new AuthorizationAttributeSourceAdvisor();
        advisor.setSecurityManager(securityManager);
        return advisor;
    }
}