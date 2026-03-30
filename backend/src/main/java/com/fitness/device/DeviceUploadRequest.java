package com.fitness.device;

import lombok.Data;

import java.util.ArrayList;
import java.util.List;

@Data
public class DeviceUploadRequest {
    private String deviceId;
    private String vendor;
    private Long timestamp;
    private String signature;
    private List<DeviceMeasurementRecord> records = new ArrayList<>();
}
