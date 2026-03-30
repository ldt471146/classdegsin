package com.fitness.device;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

import java.util.LinkedHashMap;
import java.util.Map;

@Data
@Component
@ConfigurationProperties(prefix = "device")
public class DeviceProperties {
    private boolean authEnabled = true;
    private Map<String, String> secrets = new LinkedHashMap<>();
}
