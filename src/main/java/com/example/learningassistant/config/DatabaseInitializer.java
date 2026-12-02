package com.example.learningassistant.config;

import javax.sql.DataSource;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.InitializingBean;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.ClassPathResource;
import org.springframework.jdbc.datasource.init.ScriptUtils;
import org.springframework.stereotype.Component;

import java.sql.Connection;
import java.sql.SQLException;

/**
 * 启动时执行建表脚本。
 *
 * <p>MySQL 8 的 DDL 使用 {@code CREATE TABLE IF NOT EXISTS}，因此重复启动是幂等的。
 * 生产环境可把 {@code db.init} 设为 {@code false}，改由 DBA 手工执行脚本。</p>
 */
@Component
public class DatabaseInitializer implements InitializingBean {

    private static final Logger log = LoggerFactory.getLogger(DatabaseInitializer.class);

    private final DataSource dataSource;
    private final String schemaLocation;
    private final boolean enabled;

    public DatabaseInitializer(DataSource dataSource,
                               @Value("${db.schema:classpath:db/mysql/schema.sql}") String schemaLocation,
                               @Value("${db.init:true}") boolean enabled) {
        this.dataSource = dataSource;
        this.schemaLocation = schemaLocation;
        this.enabled = enabled;
    }

    @Override
    public void afterPropertiesSet() {
        if (!enabled) {
            log.info("db.init=false，跳过建表脚本");
            return;
        }
        String path = schemaLocation.startsWith("classpath:")
                ? schemaLocation.substring("classpath:".length())
                : schemaLocation;
        try (Connection connection = dataSource.getConnection()) {
            ScriptUtils.executeSqlScript(connection, new ClassPathResource(path));
            log.info("数据库初始化完成: {}", schemaLocation);
        } catch (SQLException ex) {
            throw new IllegalStateException("初始化数据库失败，请检查 MySQL 连接与建表脚本: " + schemaLocation, ex);
        }
    }
}
