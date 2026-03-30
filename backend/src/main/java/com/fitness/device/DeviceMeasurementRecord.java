package com.fitness.device;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class DeviceMeasurementRecord {
    private String studentId;
    private String name;
    private String classId;
    private String testItem;
    private Double score;
    private Double height;
    private Double weight;
    private LocalDateTime measuredAt;
}
