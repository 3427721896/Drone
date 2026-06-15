package com.drone.interceptor;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

/**
 * 认证拦截器
 * 检查用户是否已登录
 */
@Component
public class AuthenticationInterceptor implements HandlerInterceptor {

    private static final Logger logger = LoggerFactory.getLogger(AuthenticationInterceptor.class);

    // 不需要登录的URL
    private static final String[] EXCLUDE_PATHS = {
        "/login",
        "/doLogin",
        "/logout",
        "/error",
        "/static/",
        "/css/",
        "/js/",
        "/images/",
        "/fonts/",
        "/webjars/",
        "/favicon.ico"
    };

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        String requestUri = request.getRequestURI();
        
        // 检查是否是不需要登录的路径
        for (String excludePath : EXCLUDE_PATHS) {
            if (requestUri.startsWith(excludePath) || requestUri.equals(excludePath)) {
                return true;
            }
        }
        
        // 检查用户是否已登录
        HttpSession session = request.getSession();
        Object user = session.getAttribute("currentUser");
        
        if (user == null) {
            logger.warn("未登录访问: {}", requestUri);
            
            // 判断是AJAX请求还是普通请求
            if (isAjaxRequest(request)) {
                response.setContentType("application/json;charset=UTF-8");
                response.setStatus(401);
                response.getWriter().write("{\"code\":401,\"message\":\"请先登录\",\"success\":false}");
            } else {
                // 重定向到登录页面
                response.sendRedirect("/login");
            }
            return false;
        }
        
        return true;
    }

    /**
     * 判断是否为AJAX请求
     */
    private boolean isAjaxRequest(HttpServletRequest request) {
        String requestedWith = request.getHeader("X-Requested-With");
        return "XMLHttpRequest".equals(requestedWith);
    }
}
