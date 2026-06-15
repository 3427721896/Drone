package com.drone.controller;

import com.drone.entity.Drone;
import com.drone.entity.common.PageResult;
import com.drone.entity.common.Result;
import com.drone.service.DroneService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 无人机管理控制器（前后端分离REST API）
 */
@RestController
@RequestMapping("/drone")
public class DroneController {

    @Autowired
    private DroneService droneService;

    /**
     * 分页查询无人机列表
     */
    @GetMapping("/list")
    public Result<PageResult<Drone>> list(
            @RequestParam(defaultValue = "1") int pageNum,
            @RequestParam(defaultValue = "10") int pageSize,
            @RequestParam(required = false) String droneName,
            @RequestParam(required = false) String model,
            @RequestParam(required = false) String manufacturer,
            @RequestParam(required = false) String status) {

        Map<String, Object> params = new HashMap<>();
        params.put("droneName", droneName);
        params.put("model", model);
        params.put("manufacturer", manufacturer);
        params.put("status", status);

        PageResult<Drone> pageResult = droneService.getByPage(pageNum, pageSize, params);

        return Result.success(pageResult);
    }

    /**
     * 根据ID获取无人机详情
     */
    @GetMapping("/detail/{id}")
    public Result<Drone> detail(@PathVariable Integer id) {
        Drone drone = droneService.getById(id);
        if (drone == null) {
            return Result.error(Result.CODE_NOT_FOUND, "无人机不存在");
        }
        return Result.success(drone);
    }

    /**
     * 保存无人机（新增/更新）
     */
    @PostMapping("/save")
    public Result<Drone> save(@Valid @RequestBody Drone drone, BindingResult bindingResult) {
        if (bindingResult.hasErrors()) {
            return Result.error(bindingResult.getFieldError().getDefaultMessage());
        }
        
        if (drone.getId() == null) {
            return droneService.add(drone);
        } else {
            return droneService.update(drone);
        }
    }

    /**
     * 删除无人机
     */
    @DeleteMapping("/delete/{id}")
    public Result<Void> delete(@PathVariable Integer id) {
        return droneService.delete(id);
    }

    /**
     * 批量删除无人机
     */
    @PostMapping("/deleteBatch")
    public Result<Void> deleteBatch(@RequestParam Integer[] ids) {
        return droneService.deleteBatch(ids);
    }

    /**
     * 生成无人机属性（AI自动生成）
     */
    @PostMapping("/generate")
    public Result<Drone> generateAttributes(
            @RequestParam String droneName,
            @RequestParam(required = false) String manufacturer) {
        
        if (droneName == null || droneName.trim().isEmpty()) {
            return Result.error("无人机名称不能为空");
        }
        
        Drone drone = droneService.generateDroneAttributes(droneName.trim(), manufacturer);
        return Result.success("生成成功", drone);
    }

    /**
     * 检查序列号是否存在
     */
    @GetMapping("/checkSerialNumber")
    public Result<Boolean> checkSerialNumber(
            @RequestParam String serialNumber,
            @RequestParam(required = false) Integer excludeId) {
        
        Drone drone = droneService.getBySerialNumber(serialNumber);
        boolean exists = false;
        
        if (drone != null) {
            if (excludeId == null || !excludeId.equals(drone.getId())) {
                exists = true;
            }
        }
        
        return Result.success(exists);
    }

    /**
     * 获取所有无人机（用于下拉选择）
     */
    @GetMapping("/all")
    public Result<List<Drone>> getAll() {
        return Result.success(droneService.getAll());
    }
}