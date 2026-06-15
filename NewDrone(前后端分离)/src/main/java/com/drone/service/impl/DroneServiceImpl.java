package com.drone.service.impl;

import com.drone.dao.mapper.DroneMapper;
import com.drone.entity.Drone;
import com.drone.entity.common.PageResult;
import com.drone.entity.common.Result;
import com.drone.service.DroneService;
import com.drone.util.DroneAttributeGenerator;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;

/**
 * 无人机服务实现类
 */
@Service
public class DroneServiceImpl implements DroneService {

    @Autowired
    private DroneMapper droneMapper;

    @Override
    public Drone getById(Integer id) {
        return droneMapper.selectById(id);
    }

    @Override
    public List<Drone> getAll() {
        return droneMapper.selectAll();
    }

    @Override
    public PageResult<Drone> getByPage(int pageNum, int pageSize, Map<String, Object> params) {
        if (params == null) {
            params = new HashMap<>();
        }

        // 计算偏移量
        int offset = (pageNum - 1) * pageSize;

        // 查询总数
        Long total = droneMapper.count(params);

        // 添加分页参数
        params.put("offset", offset);
        params.put("limit", pageSize);

        // 查询数据
        List<Drone> list = droneMapper.selectByPage(params);

        return new PageResult<>(pageNum, pageSize, total, list);
    }

    @Override
    @Transactional
    public Result<Drone> add(Drone drone) {
        // 检查序列号是否已存在
        if (drone.getSerialNumber() != null && !drone.getSerialNumber().isEmpty()) {
            Drone existing = droneMapper.selectBySerialNumber(drone.getSerialNumber());
            if (existing != null) {
                return Result.error("序列号已存在");
            }
        }

        // 设置默认状态
        if (drone.getStatus() == null || drone.getStatus().isEmpty()) {
            drone.setStatus(Drone.STATUS_AVAILABLE);
        }

        int result = droneMapper.insert(drone);
        if (result > 0) {
            return Result.success("添加成功", drone);
        }
        return Result.error("添加失败");
    }

    @Override
    @Transactional
    public Result<Drone> update(Drone drone) {
        // 检查无人机是否存在
        Drone existing = droneMapper.selectById(drone.getId());
        if (existing == null) {
            return Result.error("无人机不存在");
        }

        // 检查序列号是否与其他无人机重复
        if (drone.getSerialNumber() != null && !drone.getSerialNumber().isEmpty()) {
            Drone bySerialNumber = droneMapper.selectBySerialNumber(drone.getSerialNumber());
            if (bySerialNumber != null && !bySerialNumber.getId().equals(drone.getId())) {
                return Result.error("序列号已被其他无人机使用");
            }
        }

        int result = droneMapper.update(drone);
        if (result > 0) {
            return Result.success("更新成功", drone);
        }
        return Result.error("更新失败");
    }

    @Override
    @Transactional
    public Result<Void> delete(Integer id) {
        int result = droneMapper.deleteById(id);
        if (result > 0) {
            return Result.success("删除成功");
        }
        return Result.error("删除失败");
    }

    @Override
    @Transactional
    public Result<Void> deleteBatch(Integer[] ids) {
        if (ids == null || ids.length == 0) {
            return Result.error("请选择要删除的无人机");
        }
        int result = droneMapper.deleteByIds(ids);
        if (result > 0) {
            return Result.success("批量删除成功，共删除 " + result + " 条记录");
        }
        return Result.error("删除失败");
    }

    @Override
    public Drone getBySerialNumber(String serialNumber) {
        return droneMapper.selectBySerialNumber(serialNumber);
    }

    @Override
    public boolean isSerialNumberExists(String serialNumber) {
        return droneMapper.selectBySerialNumber(serialNumber) != null;
    }

    @Override
    public Long countByStatus(String status) {
        return droneMapper.countByStatus(status);
    }

    @Override
    public Drone generateDroneAttributes(String droneName, String manufacturer) {
        return DroneAttributeGenerator.generate(droneName, manufacturer);
    }
}
