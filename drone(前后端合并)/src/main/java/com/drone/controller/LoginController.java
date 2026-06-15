package com.drone.controller;
//登录和退出控制器。
import com.drone.entity.User;
import com.drone.entity.common.Result;
import com.drone.service.UserService;
import org.apache.shiro.SecurityUtils;
import org.apache.shiro.authc.AuthenticationException;
import org.apache.shiro.authc.UsernamePasswordToken;
import org.apache.shiro.subject.Subject;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpSession;

/**
 * 登录控制器
 */
@Controller
public class LoginController {

    @Autowired
    private UserService userService;

    /**
     * 登录页面
     */
    @GetMapping("/login")
    public String loginPage() {
        return "login";
    }

    /**
     * 执行登录
     */
    @PostMapping("/doLogin")
    @ResponseBody
    public Result<User> doLogin(
            @RequestParam String username,
            @RequestParam String password,
            @RequestParam(required = false, defaultValue = "false") boolean rememberMe,
            HttpSession session) {
        
        // 参数校验
        if (username == null || username.trim().isEmpty()) {
            return Result.error("用户名不能为空");
        }
        if (password == null || password.isEmpty()) {
            return Result.error("密码不能为空");
        }
        
        try {
            // 使用Shiro进行认证
            Subject subject = SecurityUtils.getSubject();
            UsernamePasswordToken token = new UsernamePasswordToken(username.trim(), password);
            token.setRememberMe(rememberMe);
            subject.login(token);
            
            // 获取用户信息
            User user = userService.getByUsernameWithRoles(username.trim());
            user.setPassword(null);
            
            // 存入session
            session.setAttribute("currentUser", user);
            
            return Result.success("登录成功", user);
            
        } catch (AuthenticationException e) {
            return Result.error("用户名或密码错误");
        }
    }

    /**
     * 退出登录
     */
    @GetMapping("/logout")
    public String logout(HttpSession session) {
        // Shiro退出
        Subject subject = SecurityUtils.getSubject();
        if (subject != null) {
            subject.logout();
        }
        
        // 清除session
        session.invalidate();
        
        return "redirect:/login";
    }

    /**
     * 首页
     */
    @GetMapping("/index")
    public String index(Model model, HttpSession session) {
        User user = (User) session.getAttribute("currentUser");
        model.addAttribute("user", user);
        return "index";
    }
}
