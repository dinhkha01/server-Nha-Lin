package com.example.QuanLyNhanVien.model.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class DataCleanupResultDTO {
    private boolean success;
    private String message;
    private int deletedWorkLogs;
    private int deletedSummaries;
    private LocalDateTime executionTime;
    private String retentionPeriod;
}
