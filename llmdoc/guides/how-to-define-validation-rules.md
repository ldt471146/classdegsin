# How to Define Custom Validation Rules

## 1. Implement the ValidationRule Interface

Create a new class implementing `ValidationRule`:

```java
public class AgeRangeValidator implements ValidationRule {
    @Override
    public ValidationResult validate(Object data) {
        // Implementation
    }
}
```

## 2. Define Validation Logic

Add your validation logic in the `validate()` method:
- Extract relevant fields from the data object
- Apply validation constraints
- Return `ValidationResult` with pass/fail status and error messages

## 3. Register the Rule

Add your rule to `CustomRuleRegistry`:

```java
CustomRuleRegistry.register("age-range", new AgeRangeValidator());
```

## 4. Configure Rule Priority

Set execution order in the registry (lower numbers execute first):
- Range validators: Priority 1
- Logical validators: Priority 2
- Custom rules: Priority 3+

## 5. Test the Rule

Verify the rule works correctly:
- Test with valid data (should pass)
- Test with invalid data (should fail with clear error messages)
- Test edge cases (boundary values)
