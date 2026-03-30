package com.fitness.device;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.LinkedHashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/device")
@CrossOrigin
public class DeviceController {
    private final DeviceIngestionService ingestionService;

    public DeviceController(DeviceIngestionService ingestionService) {
        this.ingestionService = ingestionService;
    }

    @PostMapping("/upload")
    public ResponseEntity<Map<String, Object>> uploadData(@RequestBody DeviceUploadRequest request) {
        try {
            Map<String, Object> result = ingestionService.ingest(request);
            result.put("success", true);
            return ResponseEntity.ok(result);
        } catch (IllegalArgumentException exception) {
            Map<String, Object> error = new LinkedHashMap<>();
            error.put("success", false);
            error.put("message", exception.getMessage());
            return ResponseEntity.badRequest().body(error);
        }
    }
}
