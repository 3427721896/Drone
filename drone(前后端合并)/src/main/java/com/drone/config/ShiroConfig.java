package com.drone.config;
//配置Shiro安全框架，实现用户登录认证和权限控制。
import com.drone.shiro.UserRealm;
import org.apache.shiro.mgt.SecurityManager;
import org.apache.shiro.spring.security.interceptor.AuthorizationAttributeSourceAdvisor;
import org.apache.shiro.spring.web.ShiroFilterFactoryBean;
import org.apache.shiro.web.mgt.CookieRememberMeManager;
import org.apache.shiro.web.mgt.DefaultWebSecurityManager;
import org.apache.shiro.web.servlet.SimpleCookie;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Shiro配置类
 */
@Configuration
public class ShiroConfig {

    /**
     * Shiro过滤器工厂
     */
    @Bean//配置Shiro过滤器，定义访问控制规则。
    public ShiroFilterFactoryBean shiroFilterFactoryBean(SecurityManager securityManager) {
        ShiroFilterFactoryBean shiroFilterFactoryBean = new ShiroFilterFactoryBean();
        shiroFilterFactoryBean.setSecurityManager(securityManager);
        
        // 登录页面
        shiroFilterFactoryBean.setLoginUrl("/login");
        
        // 登录成功页面
        shiroFilterFactoryBean.setSuccessUrl("/index");
        
        // 未授权页面
        shiroFilterFactoryBean.setUnauthorizedUrl("/error");
        
        // 拦截器链
        Map<String, String> filterChainDefinitionMap = new LinkedHashMap<>();
        
        // 静态资源允许匿名访问
        filterChainDefinitionMap.put("/css/**", "anon");
        filterChainDefinitionMap.put("/js/**", "anon"); 
        filterChainDefinitionMap.put("/images/**", "anon");
        filterChainDefinitionMap.put("/fonts/**", "anon");
        filterChainDefinitionMap.put("/static/**", "anon");
        filterChainDefinitionMap.put("/webjars/**", "anon");
        filterChainDefinitionMap.put("/favicon.ico", "anon");
        
        // 登录相关允许匿名访问
        filterChainDefinitionMap.put("/login", "anon");
        filterChainDefinitionMap.put("/doLogin", "anon");
        filterChainDefinitionMap.put("/logout", "logout"); //logout表示退出登录。
        
        // API接口允许匿名访问（可根据需要调整）
        filterChainDefinitionMap.put("/api/**", "anon");
        
        // 其他所有请求需要认证
        filterChainDefinitionMap.put("/**", "authc"); //*，authc表示需要认证才能访问。
        
        shiroFilterFactoryBean.setFilterChainDefinitionMap(filterChainDefinitionMap);
        
        return shiroFilterFactoryBean;
    }

    /**
     * 安全管理器
     */
    @Bean
    public SecurityManager securityManager(UserRealm userRealm) {
        DefaultWebSecurityManager securityManager = new DefaultWebSecurityManager();
        securityManager.setRealm(userRealm); //设置自定义的Realm，用于处理认证和授权逻辑。
        securityManager.setRememberMeManager(rememberMeManager()); //启用“记住我”功能。    
        return securityManager;
    }

    /**
     * 记住我管理器
     */
    @Bean
    public CookieRememberMeManager rememberMeManager() {
        CookieRememberMeManager cookieRememberMeManager = new CookieRememberMeManager();
        cookieRememberMeManager.setCookie(rememberMeCookie());
        // 加密密钥（实际生产环境应该使用更安全的密钥）
        cookieRememberMeManager.setCipherKey(java.util.Base64.getDecoder().decode("4AvVhmFLUs0KTA3Kprsdag=="));
        return cookieRememberMeManager;
    }

    /**
     * 记住我Cookie
     */
    @Bean
    public SimpleCookie rememberMeCookie() {
        SimpleCookie cookie = new SimpleCookie("rememberMe");
        cookie.setMaxAge(7 * 24 * 60 * 60); // 7天
        cookie.setHttpOnly(true); // 仅允许服务器访问Cookie，防止XSS攻击。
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
