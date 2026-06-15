package com.drone.controller;

import com.drone.entity.User;
import com.drone.entity.common.Result;
import com.drone.service.UserService;
import org.apache.shiro.SecurityUtils;
import org.apache.shiro.authc.AuthenticationException;
import org.apache.shiro.authc.UsernamePasswordToken;
import org.apache.shiro.subject.Subject;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpSession;

/**
 * 登录控制器（前后端分离REST API）
 */
@RestController
public class LoginController {

    @Autowired
    private UserService userService;

    /**
     * 执行登录
     */
    @PostMapping("/doLogin")
    public Result<User> doLogin(
            @RequestParam String username,
            @RequestParam String password,
            @RequestParam(required = false, defaultValue = "false") boolean rememberMe,
            HttpSession session) {
        
        if (username == null || username.trim().isEmpty()) {
            return Result.error("用户名不能为空");
        }
        if (password == null || password.isEmpty()) {
            return Result.error("密码不能为空");
        }
        
        try {
            Subject subject = SecurityUtils.getSubject();
            UsernamePasswordToken token = new UsernamePasswordToken(username.trim(), password);
            token.setRememberMe(rememberMe);
            subject.login(token);
            
            User user = userService.getByUsernameWithRoles(username.trim());
            user.setPassword(null);
            
            session.setAttribute("currentUser", user);
            
            return Result.success("登录成功", user);
            
        } catch (AuthenticationException e) {
            return Result.error("用户名或密码错误");
        }
    }

    /**
     * 退出登录
     */
    @PostMapping("/logout")
    public Result<Void> logout(HttpSession session) {
        Subject subject = SecurityUtils.getSubject();
        if (subject != null) {
            subject.logout();
        }
        
        session.invalidate();
        
        return Result.success("退出成功");
    }

    /**
     * 获取当前登录用户信息
     */
    @GetMapping("/user/current")
    public Result<User> currentUser(HttpSession session) {
        User user = (User) session.getAttribute("currentUser");
        if (user == null) {
            return Result.error(Result.CODE_UNAUTHORIZED, "未登录");
        }
        return Result.success(user);
    }
}