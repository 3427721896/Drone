package com.drone.config;
//数据库数据源配置类，支持SQLite和MySQL数据库切换。
import com.alibaba.druid.pool.DruidDataSource;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;

import javax.sql.DataSource;

/**
 * 数据源配置类
 * 支持SQLite和MySQL数据库切换
 */
@Configuration
public class DataSourceConfig {

    /**
     * SQLite数据源配置
     */
    @Bean
    @Profile("sqlite")
    public DataSource sqliteDataSource(
            @Value("${spring.datasource.url}") String url,
            @Value("${spring.datasource.druid.initial-size:5}") int initialSize,
            @Value("${spring.datasource.druid.min-idle:5}") int minIdle,
            @Value("${spring.datasource.druid.max-active:20}") int maxActive,
            @Value("${spring.datasource.druid.max-wait:60000}") long maxWait) {
        
        DruidDataSource dataSource = new DruidDataSource();
        dataSource.setDriverClassName("org.sqlite.JDBC");
        dataSource.setUrl(url);
        dataSource.setInitialSize(initialSize);
        dataSource.setMinIdle(minIdle);
        dataSource.setMaxActive(maxActive);
        dataSource.setMaxWait(maxWait);
        dataSource.setTestWhileIdle(true);
        dataSource.setTestOnBorrow(false);
        dataSource.setTestOnReturn(false);
        
        return dataSource;
    }

    /**
     * MySQL数据源配置
     */
    @Bean
    @Profile("mysql")
    public DataSource mysqlDataSource(
            @Value("${spring.datasource.url}") String url,
            @Value("${spring.datasource.username}") String username,
            @Value("${spring.datasource.password}") String password,
            @Value("${spring.datasource.druid.initial-size:5}") int initialSize,
            @Value("${spring.datasource.druid.min-idle:5}") int minIdle,
            @Value("${spring.datasource.druid.max-active:20}") int maxActive,
            @Value("${spring.datasource.druid.max-wait:60000}") long maxWait) {
        
        DruidDataSource dataSource = new DruidDataSource();
        dataSource.setDriverClassName("com.mysql.cj.jdbc.Driver");
        dataSource.setUrl(url);
        dataSource.setUsername(username);
        dataSource.setPassword(password);
        dataSource.setInitialSize(initialSize);
        dataSource.setMinIdle(minIdle);
        dataSource.setMaxActive(maxActive);
        dataSource.setMaxWait(maxWait);
        dataSource.setTestWhileIdle(true);
        dataSource.setTestOnBorrow(false);
        dataSource.setTestOnReturn(false);
        dataSource.setValidationQuery("SELECT 1");
        
        return dataSource;
    }
}
