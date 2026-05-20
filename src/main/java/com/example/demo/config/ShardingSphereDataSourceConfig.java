package com.example.demo.config;

import org.apache.shardingsphere.driver.api.yaml.YamlShardingSphereDataSourceFactory;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;

import javax.sql.DataSource;
import java.nio.charset.StandardCharsets;

@Configuration
public class ShardingSphereDataSourceConfig {

    private static final Logger log = LoggerFactory.getLogger(ShardingSphereDataSourceConfig.class);

    private final NacosConfigManager nacosConfigManager;

    public ShardingSphereDataSourceConfig(final NacosConfigManager nacosConfigManager) {
        this.nacosConfigManager = nacosConfigManager;
    }

    @Bean
    @Primary
    public DataSource shardingSphereDataSource() throws Exception {
        String nacosConfig = nacosConfigManager.getConfig();
        if (nacosConfig == null || nacosConfig.isBlank()) {
            throw new IllegalStateException("ShardingSphere config not found in Nacos. " +
                    "Please ensure the config exists: dataId=" + nacosConfigManager.getDataId() +
                    ", group=" + nacosConfigManager.getGroupId());
        }
        log.info("Successfully loaded ShardingSphere config from Nacos");
        return YamlShardingSphereDataSourceFactory.createDataSource(
                nacosConfig.getBytes(StandardCharsets.UTF_8));
    }
}