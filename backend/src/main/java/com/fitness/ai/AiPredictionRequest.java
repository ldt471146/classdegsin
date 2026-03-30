package com.fitness.ai;

import lombok.Data;

@Data
public class AiPredictionRequest {
    private String mode;
    private String studentId;
    private String classId;
    private String gender;
    private String focus;
}
