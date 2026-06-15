package com.drone.entity;

import javax.validation.constraints.*;
import java.math.BigDecimal;

/**
 * 无人机实体类
 */
public class Drone {

    private Integer id;

    @NotBlank(message = "无人机名称不能为空")
    @Size(max = 100, message = "无人机名称长度不能超过100个字符")
    private String droneName;

    @Size(max = 50, message = "型号长度不能超过50个字符")
    private String model;

    @Size(max = 100, message = "制造商长度不能超过100个字符")
    private String manufacturer;

    @Size(max = 100, message = "序列号长度不能超过100个字符")
    private String serialNumber;

    @DecimalMin(value = "0.01", message = "重量必须大于0")
    @Digits(integer = 8, fraction = 2, message = "重量格式不正确")
    private BigDecimal weight;

    @Min(value = 1, message = "最大飞行时间必须大于0")
    private Integer maxFlightTime;

    @DecimalMin(value = "0.01", message = "最大飞行距离必须大于0")
    @Digits(integer = 8, fraction = 2, message = "最大飞行距离格式不正确")
    private BigDecimal maxFlightDistance;

    @DecimalMin(value = "0.01", message = "最大速度必须大于0")
    @Digits(integer = 8, fraction = 2, message = "最大速度格式不正确")
    private BigDecimal maxSpeed;

    @Size(max = 50, message = "相机分辨率长度不能超过50个字符")
    private String cameraResolution;

    @Min(value = 1, message = "电池容量必须大于0")
    private Integer batteryCapacity;

    @DecimalMin(value = "0.01", message = "控制范围必须大于0")
    @Digits(integer = 8, fraction = 2, message = "控制范围格式不正确")
    private BigDecimal controlRange;

    private String purchaseDate;

    private String status;

    private String description;

    private String createdAt;

    private String updatedAt;

    // 无人机状态常量
    public static final String STATUS_AVAILABLE = "AVAILABLE"; // 可用。
    public static final String STATUS_IN_USE = "IN_USE"; // 使用中。
    public static final String STATUS_MAINTENANCE = "MAINTENANCE"; // 维护中。
    public static final String STATUS_RETIRED = "RETIRED"; // 已退役。

    // 构造函数
    public Drone() {
    }

    // Getters and Setters
    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }

    public String getDroneName() { return droneName; }
    public void setDroneName(String droneName) { this.droneName = droneName; }

    public String getModel() { return model; }
    public void setModel(String model) { this.model = model; }

    public String getManufacturer() { return manufacturer; }
    public void setManufacturer(String manufacturer) { this.manufacturer = manufacturer; }

    public String getSerialNumber() { return serialNumber; }
    public void setSerialNumber(String serialNumber) { this.serialNumber = serialNumber; }

    public BigDecimal getWeight() { return weight; }
    public void setWeight(BigDecimal weight) { this.weight = weight; }

    public Integer getMaxFlightTime() { return maxFlightTime; }
    public void setMaxFlightTime(Integer maxFlightTime) { this.maxFlightTime = maxFlightTime; }

    public BigDecimal getMaxFlightDistance() { return maxFlightDistance; }
    public void setMaxFlightDistance(BigDecimal maxFlightDistance) { this.maxFlightDistance = maxFlightDistance; }

    public BigDecimal getMaxSpeed() { return maxSpeed; }
    public void setMaxSpeed(BigDecimal maxSpeed) { this.maxSpeed = maxSpeed; }

    public String getCameraResolution() { return cameraResolution; }
    public void setCameraResolution(String cameraResolution) { this.cameraResolution = cameraResolution; }

    public Integer getBatteryCapacity() { return batteryCapacity; }
    public void setBatteryCapacity(Integer batteryCapacity) { this.batteryCapacity = batteryCapacity; }

    public BigDecimal getControlRange() { return controlRange; }
    public void setControlRange(BigDecimal controlRange) { this.controlRange = controlRange; }

    public String getPurchaseDate() { return purchaseDate; }
    public void setPurchaseDate(String purchaseDate) { this.purchaseDate = purchaseDate; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public String getCreatedAt() { return createdAt; }
    public void setCreatedAt(String createdAt) { this.createdAt = createdAt; }

    public String getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(String updatedAt) { this.updatedAt = updatedAt; }

    @Override
    public String toString() {
        return "Drone{" +
                "id=" + id +
                ", droneName='" + droneName + '\'' +
                ", model='" + model + '\'' +
                ", manufacturer='" + manufacturer + '\'' +
                ", serialNumber='" + serialNumber + '\'' +
                ", status='" + status + '\'' +
                '}';
    }
}
