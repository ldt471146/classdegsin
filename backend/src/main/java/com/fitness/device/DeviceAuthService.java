package com.fitness.device;

import org.springframework.stereotype.Service;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.Locale;

@Service
public class DeviceAuthService {
    private final DeviceProperties properties;

    public DeviceAuthService(DeviceProperties properties) {
        this.properties = properties;
    }

    public void verify(DeviceUploadRequest request) {
        if (!properties.isAuthEnabled()) {
            return;
        }

        if (request.getDeviceId() == null || request.getDeviceId().isBlank()) {
            throw new IllegalArgumentException("deviceId 不能为空");
        }

        String secret = properties.getSecrets().get(request.getDeviceId());
        if (secret == null || secret.isBlank()) {
            throw new IllegalArgumentException("未知设备，未注册的 deviceId");
        }

        if (request.getTimestamp() == null) {
            throw new IllegalArgumentException("timestamp 不能为空");
        }

        if (request.getSignature() == null || request.getSignature().isBlank()) {
            throw new IllegalArgumentException("signature 不能为空");
        }

        String payload = request.getDeviceId() + "|" + request.getVendor() + "|" + request.getTimestamp() + "|" + secret;
        String expected = sha256(payload);
        if (!expected.equalsIgnoreCase(request.getSignature())) {
            throw new IllegalArgumentException("设备签名校验失败");
        }
    }

    private String sha256(String source) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] bytes = digest.digest(source.getBytes(StandardCharsets.UTF_8));
            StringBuilder builder = new StringBuilder();
            for (byte value : bytes) {
                builder.append(String.format(Locale.ROOT, "%02x", value));
            }
            return builder.toString();
        } catch (Exception exception) {
            throw new IllegalStateException("签名计算失败", exception);
        }
    }
}
