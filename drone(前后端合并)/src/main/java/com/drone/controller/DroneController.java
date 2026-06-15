package com.drone.controller;
//无人机管理控制器。
import com.drone.entity.Drone;
import com.drone.entity.common.PageResult;
import com.drone.entity.common.Result;
import com.drone.service.DroneService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 无人机管理控制器
 */
@Controller
@RequestMapping("/drone")
public class DroneController {

    @Autowired
    private DroneService droneService;

    /**
     * 无人机列表页面
     */
    @GetMapping("/list")
    public String list(
            @RequestParam(defaultValue = "1") int pageNum,
            @RequestParam(defaultValue = "10") int pageSize,
            @RequestParam(required = false) String droneName,
            @RequestParam(required = false) String model,
            @RequestParam(required = false) String manufacturer,
            @RequestParam(required = false) String status,
            org.springframework.ui.Model uiModel) {

        Map<String, Object> params = new HashMap<>();
        params.put("droneName", droneName);
        params.put("model", model);
        params.put("manufacturer", manufacturer);
        params.put("status", status);

        PageResult<Drone> pageResult = droneService.getByPage(pageNum, pageSize, params);

        uiModel.addAttribute("pageResult", pageResult);
        uiModel.addAttribute("droneName", droneName);
        uiModel.addAttribute("model", model);
        uiModel.addAttribute("manufacturer", manufacturer);
        uiModel.addAttribute("status", status);
        
        return "drone/list";
    }

    /**
     * 新增无人机页面
     */
    @GetMapping("/add")
    public String addPage(Model model) {
        model.addAttribute("drone", new Drone());
        model.addAttribute("statusList", getStatusList());
        return "drone/form";
    }

    /**
     * 编辑无人机页面
     */
    @GetMapping("/edit/{id}")
    public String editPage(@PathVariable Integer id, Model model) {
        Drone drone = droneService.getById(id);
        if (drone == null) {
            return "redirect:/drone/list";
        }
        model.addAttribute("drone", drone);
        model.addAttribute("statusList", getStatusList());
        return "drone/form";
    }

    /**
     * 查看无人机详情
     */
    @GetMapping("/detail/{id}")
    public String detailPage(@PathVariable Integer id, Model model) {
        Drone drone = droneService.getById(id);
        if (drone == null) {
            return "redirect:/drone/list";
        }
        model.addAttribute("drone", drone);
        return "drone/detail";
    }

    /**
     * 保存无人机（新增/更新）
     */
    @PostMapping("/save")
    @ResponseBody
    public Result<Drone> save(@Valid @RequestBody Drone drone, BindingResult bindingResult) {
        // 参数校验
        if (bindingResult.hasErrors()) {
            return Result.error(bindingResult.getFieldError().getDefaultMessage());
        }
        
        if (drone.getId() == null) {
            // 新增
            return droneService.add(drone);
        } else {
            // 更新
            return droneService.update(drone);
        }
    }

    /**
     * 删除无人机
     */
    @PostMapping("/delete/{id}")
    @ResponseBody
    public Result<Void> delete(@PathVariable Integer id) {
        return droneService.delete(id);
    }

    /**
     * 批量删除无人机
     */
    @PostMapping("/deleteBatch")
    @ResponseBody
    public Result<Void> deleteBatch(@RequestParam Integer[] ids) {
        return droneService.deleteBatch(ids);
    }

    /**
     * 生成无人机属性（AI自动生成）
     */
    @PostMapping("/generate")
    @ResponseBody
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
    @ResponseBody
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
    @ResponseBody
    public Result<List<Drone>> getAll() {
        return Result.success(droneService.getAll());
    }

    /**
     * 获取状态列表
     */
    private Map<String, String> getStatusList() {
        Map<String, String> statusList = new HashMap<>();
        statusList.put(Drone.STATUS_AVAILABLE, "可用");
        statusList.put(Drone.STATUS_IN_USE, "使用中");
        statusList.put(Drone.STATUS_MAINTENANCE, "维护中");
        statusList.put(Drone.STATUS_RETIRED, "已退役");
        return statusList;
    }
}
