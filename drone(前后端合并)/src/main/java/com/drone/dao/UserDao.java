package com.drone.dao;

import com.drone.entity.User;

import java.util.List;

/**
 * 用户数据访问接口
 */
public interface UserDao {

    /**
     * 根据用户名查询用户
     */
    User selectByUsername(String username);

    /**
     * 根据用户名查询用户及其角色
     */
    User selectByUsernameWithRoles(String username);

    /**
     * 根据ID查询用户
     */
    User selectById(Integer id);

    /**
     * 查询所有用户
     */
    List<User> selectAll();

    /**
     * 插入用户
     */
    int insert(User user);

    /**
     * 更新用户
     */
    int update(User user);

    /**
     * 更新密码
     */
    int updatePassword(@org.apache.ibatis.annotations.Param("id") Integer id, 
                      @org.apache.ibatis.annotations.Param("password") String password);

    /**
     * 删除用户
     */
    int deleteById(Integer id);

    /**
     * 插入用户角色关联
     */
    int insertUserRole(@org.apache.ibatis.annotations.Param("userId") Integer userId, 
                      @org.apache.ibatis.annotations.Param("roleId") Integer roleId);

    /**
     * 删除用户所有角色
     */
    int deleteUserRoles(Integer userId);
}
