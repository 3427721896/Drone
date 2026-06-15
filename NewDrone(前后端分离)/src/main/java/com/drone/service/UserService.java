package com.drone.service;

import com.drone.entity.User;
import com.drone.entity.common.Result;

import java.util.List;

/**
 * 用户服务接口
 */
public interface UserService {

    /**
     * 根据用户名查询用户
     */
    User getByUsername(String username);

    /**
     * 根据用户名查询用户及其角色
     */
    User getByUsernameWithRoles(String username);

    /**
     * 用户登录
     */
    Result<User> login(String username, String password);

    /**
     * 查询所有用户
     */
    List<User> getAll();

    /**
     * 新增用户
     */
    Result<User> add(User user);

    /**
     * 更新用户
     */
    Result<User> update(User user);

    /**
     * 删除用户
     */
    Result<Void> delete(Integer id);

    /**
     * 修改密码
     */
    Result<Void> changePassword(Integer id, String oldPassword, String newPassword);
}
