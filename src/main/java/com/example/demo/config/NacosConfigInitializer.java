package com.example.demo.config;

import jakarta.annotation.PostConstruct;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

@Component
public class NacosConfigInitializer {

    private static final Logger log = LoggerFactory.getLogger(NacosConfigInitializer.class);

    private final NacosConfigManager nacosConfigManager;

    public NacosConfigInitializer(NacosConfigManager nacosConfigManager) {
        this.nacosConfigManager = nacosConfigManager;
    }

    @PostConstruct
    public void init() {
        String config = nacosConfigManager.getConfig();
        if (config != null) {
            log.info("ShardingSphere config already exists in Nacos. dataId={}, group={}",
                    nacosConfigManager.getDataId(), nacosConfigManager.getGroupId());
        } else {
            log.warn("ShardingSphere config not found in Nacos. The application will use local fallback config. " +
                    "dataId={}, group={}", nacosConfigManager.getDataId(), nacosConfigManager.getGroupId());
        }
    }
}