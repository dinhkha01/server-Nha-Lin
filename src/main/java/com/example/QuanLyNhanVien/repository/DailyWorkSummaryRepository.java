package com.example.QuanLyNhanVien.repository;

import com.example.QuanLyNhanVien.model.entity.DailyWorkSummary;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface DailyWorkSummaryRepository extends JpaRepository<DailyWorkSummary, Long> {
    Optional<DailyWorkSummary> findByStaffIdAndWorkDate(Long staffId, LocalDate workDate);
    List<DailyWorkSummary> findByStaffIdAndWorkDateBetween(Long staffId, LocalDate start, LocalDate end);
    
    @Modifying
    @Query("DELETE FROM DailyWorkSummary d WHERE d.workDate < :cutoffDate")
    int deleteByWorkDateBefore(@Param("cutoffDate") LocalDate cutoffDate);
    
    @Query("SELECT COUNT(d) FROM DailyWorkSummary d WHERE d.workDate < :cutoffDate")
    long countByWorkDateBefore(@Param("cutoffDate") LocalDate cutoffDate);
}


