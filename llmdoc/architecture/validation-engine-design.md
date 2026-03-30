# Validation Engine Architecture

## 1. Identity

- **What it is:** A rule-based data validation engine that ensures data accuracy through custom validation rules, range checks, and logical validation.
- **Purpose:** Validate fitness test data from multiple sources (manual entry, Excel import, smart devices) before persistence, preventing invalid data from entering the system.

## 2. Core Components

- `ValidationEngine`: Orchestrates the validation pipeline, applies rules sequentially, and aggregates validation results.
- `ValidationRule`: Abstract interface defining the contract for all validation rules (`validate()` method).
- `RangeValidator`: Validates numeric values against min/max boundaries (e.g., height: 100-250cm, weight: 20-200kg).
- `LogicalValidator`: Enforces cross-field logical constraints (e.g., BMI consistency with height/weight).
- `CustomRuleRegistry`: Manages user-defined validation rules, supports dynamic rule registration and retrieval.
- `ValidationResult`: Encapsulates validation outcome (pass/fail), error messages, and field-level error details.

## 3. Execution Flow (LLM Retrieval Map)

- **1. Data Ingestion:** Raw data enters via `DataCollectionController` (manual/Excel/device API).
- **2. Pre-validation:** `ValidationEngine.validate(data)` is invoked before database persistence.
- **3. Rule Loading:** Engine retrieves applicable rules from `CustomRuleRegistry` based on data type (e.g., fitness test item).
- **4. Sequential Validation:** Each rule executes in priority order:
  - `RangeValidator` checks numeric boundaries first.
  - `LogicalValidator` verifies cross-field consistency.
  - Custom rules (if registered) execute last.
- **5. Result Aggregation:** `ValidationResult` collects all errors; if any rule fails, data is rejected.
- **6. Error Handling:** Failed validation returns HTTP 400 with detailed error messages to the client.
- **7. Success Path:** Valid data proceeds to `DataService` for persistence.

## 4. Design Rationale

- **Rule Extensibility:** Interface-based design allows adding new validators without modifying core engine logic.
- **Fail-Fast Strategy:** Validation occurs before database operations to minimize rollback overhead.
- **Centralized Registry:** `CustomRuleRegistry` enables runtime rule management without code redeployment.
