package com.drone.controller;
//REST API控制器，提供API接口供外部调用，即外部系统对接。
import com.drone.entity.Drone;
import com.drone.entity.common.Result;
import com.drone.service.DroneService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * REST API控制器
 * 提供API接口供外部调用
 */
@RestController
@RequestMapping("/api")
public class ApiController {

    @Autowired
    private DroneService droneService;

    /**
     * 获取无人机列表
     */
    @GetMapping("/drones")
    public Result<List<Drone>> getDrones(
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String manufacturer) {
        
        Map<String, Object> params = new HashMap<>();
        params.put("status", status);
        params.put("manufacturer", manufacturer);
        
        List<Drone> list = droneService.getAll();
        return Result.success(list);
    }

    /**
     * 获取单个无人机
     */
    @GetMapping("/drones/{id}")
    public Result<Drone> getDrone(@PathVariable Integer id) {
        Drone drone = droneService.getById(id);
        if (drone == null) {
            return Result.error(Result.CODE_NOT_FOUND, "无人机不存在");
        }
        return Result.success(drone);
    }

    /**
     * 创建无人机
     */
    @PostMapping("/drones")
    public Result<Drone> createDrone(@RequestBody Drone drone) {
        return droneService.add(drone);
    }

    /**
     * 更新无人机
     */
    @PutMapping("/drones/{id}")
    public Result<Drone> updateDrone(@PathVariable Integer id, @RequestBody Drone drone) {
        drone.setId(id);
        return droneService.update(drone);
    }

    /**
     * 删除无人机
     */
    @DeleteMapping("/drones/{id}")
    public Result<Void> deleteDrone(@PathVariable Integer id) {
        return droneService.delete(id);
    }

    /**
     * 获取无人机统计信息
     */
    @GetMapping("/drones/statistics")
    public Result<Map<String, Object>> getStatistics() {
        Map<String, Object> statistics = new HashMap<>();
        
        statistics.put("total", droneService.getAll().size());
        statistics.put("available", droneService.countByStatus(Drone.STATUS_AVAILABLE));
        statistics.put("inUse", droneService.countByStatus(Drone.STATUS_IN_USE));
        statistics.put("maintenance", droneService.countByStatus(Drone.STATUS_MAINTENANCE));
        statistics.put("retired", droneService.countByStatus(Drone.STATUS_RETIRED));
        
        return Result.success(statistics);
    }
}
