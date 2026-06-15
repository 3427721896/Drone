package com.drone.config;
//配置MyBatis框架，实现Java实体类对象与数据表之间的映射关系。
import org.apache.ibatis.session.SqlSessionFactory;
import org.mybatis.spring.SqlSessionFactoryBean;
import org.mybatis.spring.annotation.MapperScan;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.io.support.PathMatchingResourcePatternResolver;
import org.springframework.jdbc.datasource.DataSourceTransactionManager;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.annotation.EnableTransactionManagement;

import javax.sql.DataSource;

/**
 * MyBatis配置类
 */
@Configuration
@EnableTransactionManagement//启用事务管理。
@MapperScan("com.drone.dao.mapper")//扫描Mapper接口所在的包。
public class MyBatisConfig {

    @Bean
    public SqlSessionFactory sqlSessionFactory(DataSource dataSource) throws Exception {
        SqlSessionFactoryBean sessionFactory = new SqlSessionFactoryBean();
        sessionFactory.setDataSource(dataSource); //设置数据源。
        
        // 设置Mapper XML文件位置
        PathMatchingResourcePatternResolver resolver = new PathMatchingResourcePatternResolver(); 
        sessionFactory.setMapperLocations(resolver.getResources("classpath:mapper/**/*.xml")); //设置Mapper XML文件所在的路径。
        
        // 设置类型别名包
        sessionFactory.setTypeAliasesPackage("com.drone.entity"); //设置实体类所在的包。
        
        return sessionFactory.getObject();
    }

    @Bean
    public PlatformTransactionManager transactionManager(DataSource dataSource) {
        return new DataSourceTransactionManager(dataSource);
    }
}
