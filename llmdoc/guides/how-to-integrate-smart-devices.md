# How to Integrate Smart Devices

A guide for connecting smart fitness testing devices to the system via API.

1. **Register Device:** Admin creates device profile in System Management > Device Registry. Record the generated API Key and Device ID.

2. **Configure Device:** Input system API endpoint (`https://your-domain/api/device/data`), API Key, and Device ID into device settings. Test connection via device's "Ping" function.

3. **Map Data Fields:** Define field mapping in device config: device output fields → system fields (Student ID, Test Item, Score, Timestamp). Use `DeviceIntegrationService.transform()` for custom transformations.

4. **Enable Auto-Sync:** Set sync mode (real-time push or scheduled pull). For real-time, device POSTs data immediately after each test. For scheduled, system polls device API every N minutes.

5. **Monitor & Troubleshoot:** Check Device Management dashboard for sync status, error logs, and data volume. Common issues: authentication failure (verify API Key), data format mismatch (check field mapping), network timeout (adjust retry settings).

**Supported Device Types:**
- Electronic stopwatches (50m sprint, 800m/1000m run)
- Digital grip dynamometers
- Ultrasonic height/weight scales
- Custom devices via REST API adapter
