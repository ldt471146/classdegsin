package com.fitness.export;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class ExportQuery {
    private String studentId;
    private String classId;
    private String testItem;
    private String dataSource;
    private Double minScore;
    private Double maxScore;
    private LocalDateTime startDate;
    private LocalDateTime endDate;
}
