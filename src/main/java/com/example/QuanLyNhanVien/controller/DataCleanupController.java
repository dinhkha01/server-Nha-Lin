package com.example.QuanLyNhanVien.controller;

import com.example.QuanLyNhanVien.model.dto.DataCleanupResultDTO;
import com.example.QuanLyNhanVien.service.DataCleanupService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/admin/cleanup")
@RequiredArgsConstructor
public class DataCleanupController {
    
    private final DataCleanupService dataCleanupService;
    
    @PostMapping("/manual")
    public ResponseEntity<DataCleanupResultDTO> manualCleanup() {
        try {
            DataCleanupResultDTO result = dataCleanupService.manualCleanup();
            return ResponseEntity.ok(result);
        } catch (Exception e) {
            DataCleanupResultDTO errorResult = new DataCleanupResultDTO(
                false, 
                "Data cleanup failed: " + e.getMessage(), 
                0, 
                0, 
                java.time.LocalDateTime.now(), 
                "N/A"
            );
            return ResponseEntity.internalServerError().body(errorResult);
        }
    }
    
    @GetMapping("/count")
    public ResponseEntity<Map<String, Object>> getOldDataCount() {
        long count = dataCleanupService.getOldDataCount();
        Map<String, Object> response = new HashMap<>();
        response.put("oldDataCount", count);
        response.put("message", count > 0 ? 
            "Found " + count + " old records that can be cleaned up" : 
            "No old data found");
        return ResponseEntity.ok(response);
    }
}
