package com.example.demo.config;

import com.alibaba.nacos.api.NacosFactory;
import com.alibaba.nacos.api.PropertyKeyConst;
import com.alibaba.nacos.api.config.ConfigService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import jakarta.annotation.PostConstruct;
import java.util.Properties;

@Component
public class NacosConfigManager {

    private static final Logger log = LoggerFactory.getLogger(NacosConfigManager.class);

    @Value("${nacos.server-addr}")
    private String serverAddr;

    @Value("${nacos.namespace}")
    private String namespace;

    @Value("${nacos.username:nacos}")
    private String username;

    @Value("${nacos.password:nacos}")
    private String password;

    @Value("${nacos.config.data-id}")
    private String dataId;

    @Value("${nacos.config.group}")
    private String groupId;

    private ConfigService configService;

    @PostConstruct
    public void init() {
        try {
            Properties nacosProps = new Properties();
            nacosProps.put(PropertyKeyConst.SERVER_ADDR, serverAddr);
            nacosProps.put(PropertyKeyConst.NAMESPACE, namespace);
            nacosProps.put(PropertyKeyConst.USERNAME, username);
            nacosProps.put(PropertyKeyConst.PASSWORD, password);

            configService = NacosFactory.createConfigService(nacosProps);
            log.info("NacosConfigManager initialized successfully. serverAddr={}, namespace={}", serverAddr, namespace);
        } catch (Exception e) {
            log.warn("Failed to initialize NacosConfigManager: {}", e.getMessage());
        }
    }

    public String getConfig() {
        try {
            return configService.getConfig(dataId, groupId, 5000);
        } catch (Exception e) {
            log.warn("Failed to get config from Nacos: {}", e.getMessage());
            return null;
        }
    }

    public boolean publishConfig(String content) {
        try {
            return configService.publishConfig(dataId, groupId, content);
        } catch (Exception e) {
            log.warn("Failed to publish config to Nacos: {}", e.getMessage());
            return false;
        }
    }

    public boolean removeConfig() {
        try {
            return configService.removeConfig(dataId, groupId);
        } catch (Exception e) {
            log.warn("Failed to remove config from Nacos: {}", e.getMessage());
            return false;
        }
    }

    public String getDataId() {
        return dataId;
    }

    public String getGroupId() {
        return groupId;
    }
}