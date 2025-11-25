package com.example.QuanLyNhanVien.service;

import com.example.QuanLyNhanVien.model.dto.DataCleanupResultDTO;
import com.example.QuanLyNhanVien.repository.DailyWorkSummaryRepository;
import com.example.QuanLyNhanVien.repository.WorkLogRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
@Slf4j
public class DataCleanupService {
    
    private final WorkLogRepository workLogRepository;
    private final DailyWorkSummaryRepository dailyWorkSummaryRepository;
    
    @Value("${app.data.retention.months:6}")
    private int retentionMonths;
    
    @Value("${app.data.cleanup.enabled:true}")
    private boolean cleanupEnabled;

    @Transactional
    public DataCleanupResultDTO cleanupOldData() {
        LocalDateTime executionTime = LocalDateTime.now();
        
        if (!cleanupEnabled) {
            log.info("Data cleanup is disabled");
            return new DataCleanupResultDTO(false, "Data cleanup is disabled", 0, 0, 
                    executionTime, retentionMonths + " months");
        }
        
        LocalDate cutoffDate = LocalDate.now().minusMonths(retentionMonths);
        log.info("Starting data cleanup for records older than: {}", cutoffDate);
        
        try {
            // Đếm số lượng bản ghi sẽ bị xóa
            long workLogCount = workLogRepository.countByWorkDateBefore(cutoffDate);
            long summaryCount = dailyWorkSummaryRepository.countByWorkDateBefore(cutoffDate);
            
            log.info("Found {} WorkLog records and {} DailyWorkSummary records to delete", 
                    workLogCount, summaryCount);
            
            if (workLogCount == 0 && summaryCount == 0) {
                log.info("No old data found to cleanup");
                return new DataCleanupResultDTO(true, "No old data found to cleanup", 0, 0, 
                        executionTime, retentionMonths + " months");
            }
            
            // Xóa WorkLog trước vì DailyWorkSummary có thể phụ thuộc vào nó
            int deletedWorkLogs = workLogRepository.deleteByWorkDateBefore(cutoffDate);
            log.info("Deleted {} WorkLog records", deletedWorkLogs);
            
            // Xóa DailyWorkSummary
            int deletedSummaries = dailyWorkSummaryRepository.deleteByWorkDateBefore(cutoffDate);
            log.info("Deleted {} DailyWorkSummary records", deletedSummaries);
            
            String message = String.format("Data cleanup completed successfully. Deleted %d WorkLogs, %d Summaries", 
                    deletedWorkLogs, deletedSummaries);
            log.info(message);
            
            return new DataCleanupResultDTO(true, message, deletedWorkLogs, deletedSummaries, 
                    executionTime, retentionMonths + " months");
                    
        } catch (Exception e) {
            log.error("Error during data cleanup", e);
            return new DataCleanupResultDTO(false, "Error during cleanup: " + e.getMessage(), 0, 0, 
                    executionTime, retentionMonths + " months");
        }
    }
    
    @Scheduled(cron = "0 0 2 1 * ?") // Chạy vào 2:00 AM ngày đầu tiên của mỗi tháng
    public void scheduledCleanup() {
        log.info("Starting scheduled data cleanup");
        cleanupOldData();
    }
    
    public DataCleanupResultDTO manualCleanup() {
        log.info("Starting manual data cleanup");
        return cleanupOldData();
    }
    
    public long getOldDataCount() {
        LocalDate cutoffDate = LocalDate.now().minusMonths(retentionMonths);
        long workLogCount = workLogRepository.countByWorkDateBefore(cutoffDate);
        long summaryCount = dailyWorkSummaryRepository.countByWorkDateBefore(cutoffDate);
        return workLogCount + summaryCount;
    }
}
