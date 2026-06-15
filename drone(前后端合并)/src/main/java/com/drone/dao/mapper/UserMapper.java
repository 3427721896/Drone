package com.drone.dao.mapper;

import com.drone.dao.UserDao;
import org.apache.ibatis.annotations.Mapper;

/**
 * 用户Mapper接口
 */
@Mapper
public interface UserMapper extends UserDao {
    
    // 继承UserDao的所有方法
    // 具体SQL在UserMapper.xml中定义
}
