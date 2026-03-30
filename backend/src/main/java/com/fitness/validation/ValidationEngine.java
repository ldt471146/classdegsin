package com.fitness.validation;

import com.fitness.entity.FitnessData;
import org.springframework.stereotype.Component;
import java.util.List;

@Component
public class ValidationEngine {
    private final List<ValidationRule> rules;

    public ValidationEngine(List<ValidationRule> rules) {
        this.rules = rules;
    }

    public ValidationResult validate(FitnessData data) {
        ValidationResult result = ValidationResult.success();
        for (ValidationRule rule : rules) {
            ValidationResult ruleResult = rule.validate(data);
            if (!ruleResult.isSuccess()) {
                result.getErrors().addAll(ruleResult.getErrors());
                result.setSuccess(false);
            }
        }
        return result;
    }
}
