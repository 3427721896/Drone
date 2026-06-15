package com.drone.service;

import com.drone.entity.Drone;
import com.drone.entity.common.PageResult;
import com.drone.entity.common.Result;

import java.util.List;
import java.util.Map;

/**
 * 无人机服务接口
 */
public interface DroneService { //定义无人机相关的所有业务操作。

    /**
     * 根据ID查询无人机
     */
    Drone getById(Integer id);

    /**
     * 查询所有无人机
     */
    List<Drone> getAll();

    /**
     * 分页查询无人机
     */
    PageResult<Drone> getByPage(int pageNum, int pageSize, Map<String, Object> params);

    /**
     * 新增无人机
     */
    Result<Drone> add(Drone drone);

    /**
     * 更新无人机
     */
    Result<Drone> update(Drone drone);

    /**
     * 删除无人机
     */
    Result<Void> delete(Integer id);

    /**
     * 批量删除无人机
     */
    Result<Void> deleteBatch(Integer[] ids);

    /**
     * 根据序列号查询
     */
    Drone getBySerialNumber(String serialNumber);

    /**
     * 检查序列号是否已存在
     */
    boolean isSerialNumberExists(String serialNumber);

    /**
     * 根据状态统计数量
     */
    Long countByStatus(String status);

    /**
     * 生成无人机属性（AI自动生成）
     */
    Drone generateDroneAttributes(String droneName, String manufacturer);
}
