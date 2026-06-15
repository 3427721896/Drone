package com.drone.dao.mapper;

import com.drone.dao.DroneDao;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;
import java.util.Map;

/**
 * 无人机Mapper接口
 */
@Mapper
public interface DroneMapper extends DroneDao {
    
    // 继承DroneDao的所有方法
    // 具体SQL在DroneMapper.xml中定义
}
