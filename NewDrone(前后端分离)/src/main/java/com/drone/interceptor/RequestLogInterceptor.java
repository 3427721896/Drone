package com.drone.interceptor;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;
import org.springframework.web.servlet.ModelAndView;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Enumeration;

/**
 * 请求日志拦截器
 * 记录所有HTTP请求的详细信息
 */
@Component
public class RequestLogInterceptor implements HandlerInterceptor {

    private static final Logger logger = LoggerFactory.getLogger(RequestLogInterceptor.class);
    private static final DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    // 请求开始时间存储key
    private static final String START_TIME_KEY = "requestStartTime";

    /**
     * 在请求处理之前执行
     */
    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        // 记录请求开始时间
        request.setAttribute(START_TIME_KEY, System.currentTimeMillis());
        
        // 构建请求信息
        StringBuilder logBuilder = new StringBuilder();
        logBuilder.append("\n");
        logBuilder.append("╔════════════════════════════════════════════════════════════════╗\n");
        logBuilder.append("║                    【HTTP请求信息】                              ║\n");
        logBuilder.append("╠════════════════════════════════════════════════════════════════╣\n");
        logBuilder.append(String.format("║ 请求时间: %s\n", LocalDateTime.now().format(formatter)));
        logBuilder.append(String.format("║ 请求方法: %s\n", request.getMethod()));
        logBuilder.append(String.format("║ 请求URL:  %s\n", request.getRequestURI()));
        logBuilder.append(String.format("║ 请求路径: %s\n", request.getServletPath()));
        logBuilder.append(String.format("║ 客户端IP: %s\n", getClientIp(request)));
        logBuilder.append(String.format("║ User-Agent: %s\n", request.getHeader("User-Agent")));
        logBuilder.append(String.format("║ Content-Type: %s\n", request.getContentType()));
        
        // 记录请求参数
        logBuilder.append("║ 请求参数: \n");
        Enumeration<String> paramNames = request.getParameterNames();
        if (paramNames.hasMoreElements()) {
            while (paramNames.hasMoreElements()) {
                String paramName = paramNames.nextElement();
                String paramValue = request.getParameter(paramName);
                // 隐藏敏感信息
                if (isSensitiveParam(paramName)) {
                    paramValue = "******";
                }
                logBuilder.append(String.format("║   %s = %s\n", paramName, paramValue));
            }
        } else {
            logBuilder.append("║   (无参数)\n");
        }
        
        // 记录请求头信息（选择性记录）
        logBuilder.append("║ 请求头信息: \n");
        logBuilder.append(String.format("║   Accept: %s\n", request.getHeader("Accept")));
        logBuilder.append(String.format("║   Accept-Language: %s\n", request.getHeader("Accept-Language")));
        logBuilder.append(String.format("║   Accept-Encoding: %s\n", request.getHeader("Accept-Encoding")));
        
        logBuilder.append("╚════════════════════════════════════════════════════════════════╝");
        
        logger.info(logBuilder.toString());
        
        return true;
    }

    /**
     * 在请求处理之后执行（视图渲染之前）
     */
    @Override
    public void postHandle(HttpServletRequest request, HttpServletResponse response, Object handler, ModelAndView modelAndView) throws Exception {
        // 可以在这里记录处理后的信息
    }

    /**
     * 在整个请求完成之后执行
     */
    @Override
    public void afterCompletion(HttpServletRequest request, HttpServletResponse response, Object handler, Exception ex) throws Exception {
        // 计算请求耗时
        Long startTime = (Long) request.getAttribute(START_TIME_KEY);
        long duration = System.currentTimeMillis() - startTime;
        
        StringBuilder logBuilder = new StringBuilder();
        logBuilder.append("\n");
        logBuilder.append("╔════════════════════════════════════════════════════════════════╗\n");
        logBuilder.append("║                    【HTTP响应信息】                              ║\n");
        logBuilder.append("╠════════════════════════════════════════════════════════════════╣\n");
        logBuilder.append(String.format("║ 请求URL:  %s\n", request.getRequestURI()));
        logBuilder.append(String.format("║ 响应状态: %d\n", response.getStatus()));
        logBuilder.append(String.format("║ 处理耗时: %d ms\n", duration));
        
        if (ex != null) {
            logBuilder.append(String.format("║ 异常信息: %s\n", ex.getMessage()));
        }
        
        logBuilder.append("╚════════════════════════════════════════════════════════════════╝");
        
        logger.info(logBuilder.toString());
        
        // 如果耗时超过1秒，记录警告
        if (duration > 1000) {
            logger.warn("请求处理耗时较长: {} ms, URL: {}", duration, request.getRequestURI());
        }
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
        // 多个代理情况，取第一个IP
        if (ip != null && ip.contains(",")) {
            ip = ip.substring(0, ip.indexOf(",")).trim();
        }
        return ip;
    }

    /**
     * 判断是否为敏感参数
     */
    private boolean isSensitiveParam(String paramName) {
        String lowerParam = paramName.toLowerCase();
        return lowerParam.contains("password") 
            || lowerParam.contains("pwd") 
            || lowerParam.contains("secret")
            || lowerParam.contains("token")
            || lowerParam.contains("key");
    }
}
