# How to Import Excel Data

A step-by-step guide for batch importing student physical fitness test data via Excel files.

1. **Prepare Excel File:** Use the standard template with columns: Student ID, Name, Class, Test Item, Score, Test Date. Download template from system settings.

2. **Upload File:** Navigate to Data Collection > Excel Import, click "Choose File", select your .xlsx file (max 5MB, 1000 rows per batch).

3. **Preview & Validate:** System displays first 10 rows for verification. Click "Start Import" to trigger `ExcelImportService.parseFile()` and `ValidationEngine` checks.

4. **Review Results:** Import summary shows success count and failed rows. Download error report (CSV) listing row numbers and validation failure reasons.

5. **Fix & Retry:** Correct errors in original Excel, re-upload only failed rows or entire file. System prevents duplicate imports via Student ID + Test Date uniqueness check.

**Validation Rules Applied:**
- Score range checks (e.g., 50m sprint: 5-15 seconds)
- Date format: YYYY-MM-DD
- Required fields: Student ID, Test Item, Score
- Logical checks: Test date not in future, student exists in system
