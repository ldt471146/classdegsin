# Data Collection Module Architecture

## 1. Identity

- **What it is:** A multi-channel data ingestion module supporting manual entry, Excel batch import, and smart device integration.
- **Purpose:** Collect student physical fitness test data through three methods while ensuring data accuracy via built-in validation engine.

## 2. Core Components

- `DataCollectionController.java`: REST API endpoints for all three collection methods (manual, Excel, device).
- `ManualEntryService.java`: Handles single-record manual data entry with real-time validation.
- `ExcelImportService.java`: Processes batch Excel uploads, parses rows, and validates in bulk.
- `DeviceIntegrationService.java`: Manages smart device API connections and data synchronization.
- `ValidationEngine.java`: Custom rule engine for range checks and logical validation.
- `DataRepository.java`: Persistence layer for storing validated fitness test records.

## 3. Execution Flow (LLM Retrieval Map)

### Manual Entry Flow
1. **Request:** Frontend sends POST to `DataCollectionController.createRecord()`.
2. **Validation:** `ManualEntryService` invokes `ValidationEngine.validate()` with custom rules.
3. **Persistence:** Valid data saved via `DataRepository.save()`.
4. **Response:** Returns success/error with validation messages.

### Excel Batch Import Flow
1. **Upload:** Frontend uploads Excel file to `DataCollectionController.importExcel()`.
2. **Parsing:** `ExcelImportService.parseFile()` extracts rows into data objects.
3. **Batch Validation:** Each row validated by `ValidationEngine` with error collection.
4. **Transaction:** Valid records batch-inserted; invalid rows returned with error details.
5. **Report:** Returns import summary (success count, failed rows with reasons).

### Smart Device Integration Flow
1. **Connection:** Device sends data to `DataCollectionController.receiveDeviceData()` via REST API.
2. **Authentication:** Verify device credentials and permissions.
3. **Transformation:** `DeviceIntegrationService.transform()` converts device format to internal model.
4. **Validation:** Standard validation via `ValidationEngine`.
5. **Storage:** Persisted with device metadata (device ID, timestamp).

## 4. Design Rationale

- **Unified Validation:** All three methods share the same `ValidationEngine` to ensure consistent data quality rules.
- **Modular Services:** Separate services for each collection method enable independent scaling and maintenance.
- **Error Handling:** Batch import uses partial success model—valid records saved, invalid rows reported for correction.
- **Device Flexibility:** Interface-based design allows adding new device types without core logic changes.
