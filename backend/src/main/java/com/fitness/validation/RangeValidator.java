package com.fitness.validation;

import com.fitness.entity.FitnessData;
import org.springframework.stereotype.Component;

@Component
public class RangeValidator implements ValidationRule {
    @Override
    public ValidationResult validate(FitnessData data) {
        ValidationResult result = ValidationResult.success();

        if (data.getHeight() != null && (data.getHeight() < 100 || data.getHeight() > 250)) {
            result.addError("身高必须在100-250cm之间");
        }

        if (data.getWeight() != null && (data.getWeight() < 20 || data.getWeight() > 200)) {
            result.addError("体重必须在20-200kg之间");
        }

        if (data.getScore() != null && (data.getScore() < 0 || data.getScore() > 100)) {
            result.addError("分数必须在0-100之间");
        }

        return result;
    }
}
