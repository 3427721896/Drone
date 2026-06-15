package com.drone.dao;

import com.drone.entity.Drone;
import org.apache.ibatis.annotations.Param;

import java.util.List;
import java.util.Map;

/**
 * 无人机数据访问接口
 */
public interface DroneDao {

    /**
     * 根据ID查询无人机
     */
    Drone selectById(Integer id);

    /**
     * 查询所有无人机
     */
    List<Drone> selectAll();

    /**
     * 分页条件查询
     */
    List<Drone> selectByPage(Map<String, Object> params);

    /**
     * 查询总数
     */
    Long count(Map<String, Object> params);

    /**
     * 插入无人机
     */
    int insert(Drone drone);

    /**
     * 更新无人机
     */
    int update(Drone drone);

    /**
     * 根据ID删除无人机
     */
    int deleteById(Integer id);

    /**
     * 批量删除
     */
    int deleteByIds(Integer[] ids);

    /**
     * 根据序列号查询
     */
    Drone selectBySerialNumber(String serialNumber);

    /**
     * 根据状态统计数量
     */
    Long countByStatus(String status);
}
