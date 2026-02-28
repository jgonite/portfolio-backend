package com.portfolio.api.repository;

import com.portfolio.api.entity.Asset;
import com.portfolio.api.entity.DailyPrice;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public interface DailyPriceRepository extends JpaRepository<DailyPrice, Long> {
    Optional<DailyPrice> findByAssetAndPriceDate(Asset asset, LocalDate priceDate);
    List<DailyPrice> findByAssetOrderByPriceDateAsc(Asset asset);
    List<DailyPrice> findByAssetAndPriceDateBetweenOrderByPriceDateAsc(Asset asset, LocalDate start, LocalDate end);
    boolean existsByAssetAndPriceDate(Asset asset, LocalDate priceDate);

    @Query("SELECT dp FROM DailyPrice dp WHERE dp.asset = :asset AND dp.priceDate <= :date ORDER BY dp.priceDate DESC")
    List<DailyPrice> findLatestPriceForAsset(Asset asset, LocalDate date);
}
