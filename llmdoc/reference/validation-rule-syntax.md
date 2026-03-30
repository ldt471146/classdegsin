# Validation Rule Syntax Reference

## 1. Core Summary

Quick reference for built-in validators and rule syntax in the validation engine. All validators return `ValidationResult` with boolean status and error messages.

## 2. Built-in Validators

**RangeValidator**
- Validates numeric fields against min/max boundaries
- Syntax: `new RangeValidator(fieldName, min, max)`
- Example: Height (100-250cm), Weight (20-200kg)

**LogicalValidator**
- Enforces cross-field logical constraints
- Syntax: `new LogicalValidator(expression, errorMessage)`
- Example: BMI = weight / (height/100)²

**RequiredFieldValidator**
- Ensures mandatory fields are present and non-null
- Syntax: `new RequiredFieldValidator(fieldNames...)`

## 3. Validation Result Structure

```
ValidationResult {
  boolean isValid
  List<String> errorMessages
  Map<String, String> fieldErrors
}
```

## 4. Source of Truth

- **Primary Code:** `ValidationEngine.java` - Core validation orchestration
- **Rule Interface:** `ValidationRule.java` - Contract for all validators
- **Registry:** `CustomRuleRegistry.java` - Rule management
- **Related Architecture:** `/llmdoc/architecture/validation-engine-design.md`
