package com.portfolio.api.repository;

import com.portfolio.api.entity.Asset;
import com.portfolio.api.entity.PortfolioPosition;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public interface PortfolioPositionRepository extends JpaRepository<PortfolioPosition, Long> {
    Optional<PortfolioPosition> findByAssetAndPositionDate(Asset asset, LocalDate date);
    List<PortfolioPosition> findByAssetOrderByPositionDateAsc(Asset asset);
    List<PortfolioPosition> findByPositionDateOrderByAssetAsc(LocalDate date);

    @Query("SELECT pp FROM PortfolioPosition pp WHERE pp.asset = :asset ORDER BY pp.positionDate DESC")
    List<PortfolioPosition> findLatestByAsset(Asset asset);

    @Query("SELECT pp FROM PortfolioPosition pp WHERE pp.positionDate = " +
           "(SELECT MAX(pp2.positionDate) FROM PortfolioPosition pp2) ORDER BY pp.asset.ticker")
    List<PortfolioPosition> findLatestPositions();

    void deleteByAssetAndPositionDateGreaterThanEqual(Asset asset, LocalDate date);
    void deleteByPositionDateGreaterThanEqual(LocalDate date);
}
