package com.drone.service.impl;

import com.drone.dao.mapper.UserMapper;
import com.drone.entity.User;
import com.drone.entity.common.Result;
import com.drone.service.UserService;
import com.drone.util.MD5Util;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * 用户服务实现类
 */
@Service
public class UserServiceImpl implements UserService {

    @Autowired
    private UserMapper userMapper;

    @Override
    public User getByUsername(String username) {
        return userMapper.selectByUsername(username);
    }

    @Override
    public User getByUsernameWithRoles(String username) {
        return userMapper.selectByUsernameWithRoles(username);
    }

    @Override
    public Result<User> login(String username, String password) {
        User user = userMapper.selectByUsername(username);
        if (user == null) {
            return Result.error("用户名或密码错误");
        }
        
        // 验证密码
        String encryptedPassword = MD5Util.encrypt(password);
        if (!encryptedPassword.equals(user.getPassword())) {
            return Result.error("用户名或密码错误");
        }
        
        // 检查用户状态
        if (!User.STATUS_ACTIVE.equals(user.getStatus())) {
            return Result.error("账号已被禁用");
        }
        
        // 清除密码后返回
        user.setPassword(null);
        return Result.success("登录成功", user);
    }

    @Override
    public List<User> getAll() {
        return userMapper.selectAll();
    }

    @Override
    @Transactional
    public Result<User> add(User user) {
        // 检查用户名是否已存在
        User existing = userMapper.selectByUsername(user.getUsername());
        if (existing != null) {
            return Result.error("用户名已存在");
        }
        
        // 加密密码
        if (user.getPassword() != null) {
            user.setPassword(MD5Util.encrypt(user.getPassword()));
        }
        
        // 设置默认状态
        if (user.getStatus() == null) {
            user.setStatus(User.STATUS_ACTIVE);
        }
        
        int result = userMapper.insert(user);
        if (result > 0) {
            user.setPassword(null);
            return Result.success("添加成功", user);
        }
        return Result.error("添加失败");
    }

    @Override
    @Transactional
    public Result<User> update(User user) {
        User existing = userMapper.selectById(user.getId());
        if (existing == null) {
            return Result.error("用户不存在");
        }
        
        int result = userMapper.update(user);
        if (result > 0) {
            return Result.success("更新成功", user);
        }
        return Result.error("更新失败");
    }

    @Override
    @Transactional
    public Result<Void> delete(Integer id) {
        int result = userMapper.deleteById(id);
        if (result > 0) {
            return Result.success("删除成功");
        }
        return Result.error("删除失败");
    }

    @Override
    @Transactional
    public Result<Void> changePassword(Integer id, String oldPassword, String newPassword) {
        User user = userMapper.selectById(id);
        if (user == null) {
            return Result.error("用户不存在");
        }
        
        // 验证旧密码
        String encryptedOldPassword = MD5Util.encrypt(oldPassword);
        if (!encryptedOldPassword.equals(user.getPassword())) {
            return Result.error("原密码错误");
        }
        
        // 更新密码
        String encryptedNewPassword = MD5Util.encrypt(newPassword);
        int result = userMapper.updatePassword(id, encryptedNewPassword);
        if (result > 0) {
            return Result.success("密码修改成功");
        }
        return Result.error("密码修改失败");
    }
}
