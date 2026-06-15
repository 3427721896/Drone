package com.drone.config;
//在首次启动时自动创建数据库表结构，并插入默认数据。
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.core.io.ClassPathResource;
import org.springframework.core.io.Resource;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;
import org.springframework.util.FileCopyUtils;

import javax.sql.DataSource;
import java.nio.charset.StandardCharsets;

/**
 * 数据库初始化器
 * 应用启动时自动创建表结构
 */
@Component
public class DatabaseInitializer implements CommandLineRunner {

    @Autowired
    private DataSource dataSource;

    @Override
    public void run(String... args) throws Exception {
        JdbcTemplate jdbcTemplate = new JdbcTemplate(dataSource);
        
        // 检查表是否存在
        boolean tableExists = false;
        try {
            jdbcTemplate.queryForObject("SELECT COUNT(*) FROM drone", Integer.class);
            tableExists = true;
        } catch (Exception e) {
            tableExists = false;
        }
        
        // 如果表不存在，则创建表
        if (!tableExists) {
            System.out.println("初始化数据库表结构...");
            
            // 创建无人机信息表
            String createDroneTable = "CREATE TABLE IF NOT EXISTS drone (" +
                    "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                    "drone_name VARCHAR(100) NOT NULL," +
                    "model VARCHAR(50)," +
                    "manufacturer VARCHAR(100)," +
                    "serial_number VARCHAR(100) UNIQUE," +
                    "weight DECIMAL(10,2)," +
                    "max_flight_time INTEGER," +
                    "max_flight_distance DECIMAL(10,2)," +
                    "max_speed DECIMAL(10,2)," +
                    "camera_resolution VARCHAR(50)," +
                    "battery_capacity INTEGER," +
                    "control_range DECIMAL(10,2)," +
                    "purchase_date DATE," +
                    "status VARCHAR(20) DEFAULT 'AVAILABLE'," +
                    "description TEXT," +
                    "created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP," +
                    "updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP" +
                    ")";
            
            // 创建用户表
            String createUserTable = "CREATE TABLE IF NOT EXISTS sys_user (" +
                    "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                    "username VARCHAR(50) NOT NULL UNIQUE," +
                    "password VARCHAR(100) NOT NULL," +
                    "real_name VARCHAR(50)," +
                    "email VARCHAR(100)," +
                    "phone VARCHAR(20)," +
                    "status VARCHAR(20) DEFAULT 'ACTIVE'," +
                    "created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP," +
                    "updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP" +
                    ")";
            
            // 创建角色表
            String createRoleTable = "CREATE TABLE IF NOT EXISTS sys_role (" +
                    "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                    "role_name VARCHAR(50) NOT NULL," +
                    "role_code VARCHAR(50) NOT NULL UNIQUE," +
                    "description VARCHAR(200)," +
                    "created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP" +
                    ")";
            
            // 创建用户角色关联表
            String createUserRoleTable = "CREATE TABLE IF NOT EXISTS sys_user_role (" +
                    "user_id INTEGER NOT NULL," +
                    "role_id INTEGER NOT NULL," +
                    "PRIMARY KEY (user_id, role_id)" +
                    ")";
            
            jdbcTemplate.execute(createDroneTable);
            jdbcTemplate.execute(createUserTable);
            jdbcTemplate.execute(createRoleTable);
            jdbcTemplate.execute(createUserRoleTable);
            
            // 插入默认管理员用户 (密码: admin123)
            String insertAdmin = "INSERT INTO sys_user (username, password, real_name, email, status) " +
                    "VALUES ('admin', '9300b52952603db6b8a1c62ddf6ed6b1', '系统管理员', 'admin@drone.com', 'ACTIVE')";
            
            // 插入默认角色
            String insertRole = "INSERT INTO sys_role (role_name, role_code, description) " +
                    "VALUES ('管理员', 'admin', '系统管理员，拥有所有权限'), " +
                    "('操作员', 'operator', '普通操作员，可以管理无人机信息')";
            
            // 关联管理员角色
            String insertUserRole = "INSERT INTO sys_user_role (user_id, role_id) VALUES (1, 1)";
            
            try {
                jdbcTemplate.execute(insertAdmin);
                jdbcTemplate.execute(insertRole);
                jdbcTemplate.execute(insertUserRole);
            } catch (Exception e) {
                System.out.println("默认数据可能已存在: " + e.getMessage());
            }
            
            System.out.println("数据库初始化完成！");
        }
    }
}