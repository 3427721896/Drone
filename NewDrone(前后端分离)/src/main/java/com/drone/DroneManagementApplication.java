package com.drone;
 //启动类，包含main方法，是整个项目的启动起点。
import org.springframework.boot.SpringApplication; 
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * 无人机管理系统启动类
 */
@SpringBootApplication
public class DroneManagementApplication {

    public static void main(String[] args) {
        SpringApplication.run(DroneManagementApplication.class, args);
        System.out.println("========================================");
        System.out.println("  无人机信息管理系统启动成功！");
        System.out.println("  访问地址: http://localhost:8080");
        System.out.println("========================================");
    }
}
