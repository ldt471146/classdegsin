package com.fitness.device;

import com.fitness.entity.FitnessData;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;

@Component
public class DeviceDataParser {
    public FitnessData parse(DeviceMeasurementRecord record) {
        FitnessData data = new FitnessData();
        data.setStudentId(record.getStudentId());
        data.setName(record.getName());
        data.setClassId(record.getClassId());
        data.setTestItem(record.getTestItem());
        data.setScore(record.getScore());
        data.setHeight(record.getHeight());
        data.setWeight(record.getWeight());
        data.setTestDate(record.getMeasuredAt() == null ? LocalDateTime.now() : record.getMeasuredAt());
        data.setDataSource("device");
        return data;
    }
}
