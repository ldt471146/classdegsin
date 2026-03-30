package com.fitness.validation;

import com.fitness.entity.FitnessData;

public interface ValidationRule {
    ValidationResult validate(FitnessData data);
}
