package com.fitness.device;

import com.fitness.entity.FitnessData;
import com.fitness.service.FitnessDataService;
import com.fitness.validation.ValidationResult;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
public class DeviceIngestionService {
    private final DeviceAuthService authService;
    private final DeviceDataParser parser;
    private final FitnessDataService fitnessDataService;

    public DeviceIngestionService(DeviceAuthService authService, DeviceDataParser parser, FitnessDataService fitnessDataService) {
        this.authService = authService;
        this.parser = parser;
        this.fitnessDataService = fitnessDataService;
    }

    public Map<String, Object> ingest(DeviceUploadRequest request) {
        authService.verify(request);
        if (request.getRecords() == null || request.getRecords().isEmpty()) {
            throw new IllegalArgumentException("records 不能为空");
        }

        int successCount = 0;
        List<Map<String, Object>> failedRecords = new ArrayList<>();

        for (int index = 0; index < request.getRecords().size(); index++) {
            DeviceMeasurementRecord record = request.getRecords().get(index);
            FitnessData data = parser.parse(record);
            ValidationResult result = fitnessDataService.save(data);
            if (result.isSuccess()) {
                successCount++;
                continue;
            }

            Map<String, Object> failure = new LinkedHashMap<>();
            failure.put("index", index);
            failure.put("studentId", record.getStudentId());
            failure.put("errors", result.getErrors());
            failedRecords.add(failure);
        }

        Map<String, Object> response = new LinkedHashMap<>();
        response.put("deviceId", request.getDeviceId());
        response.put("vendor", request.getVendor());
        response.put("successCount", successCount);
        response.put("failedCount", failedRecords.size());
        response.put("failedRecords", failedRecords);
        return response;
    }
}
