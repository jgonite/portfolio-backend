package com.portfolio.api.repository;

import com.portfolio.api.entity.PortfolioSummary;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public interface PortfolioSummaryRepository extends JpaRepository<PortfolioSummary, Long> {
    Optional<PortfolioSummary> findBySummaryDate(LocalDate date);

    @Query("SELECT ps FROM PortfolioSummary ps ORDER BY ps.summaryDate DESC")
    List<PortfolioSummary> findLatestSummary();

    List<PortfolioSummary> findAllByOrderBySummaryDateAsc();

    void deleteBySummaryDateGreaterThanEqual(LocalDate date);
}
