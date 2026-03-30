package com.fitness.validation;

import lombok.Data;
import java.util.*;

@Data
public class ValidationResult {
    private boolean success;
    private List<String> errors = new ArrayList<>();

    public static ValidationResult success() {
        ValidationResult result = new ValidationResult();
        result.setSuccess(true);
        return result;
    }

    public static ValidationResult fail(String error) {
        ValidationResult result = new ValidationResult();
        result.setSuccess(false);
        result.getErrors().add(error);
        return result;
    }

    public void addError(String error) {
        this.success = false;
        this.errors.add(error);
    }
}
