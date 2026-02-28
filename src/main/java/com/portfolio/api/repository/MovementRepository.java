package com.portfolio.api.repository;

import com.portfolio.api.entity.Asset;
import com.portfolio.api.entity.Movement;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

@Repository
public interface MovementRepository extends JpaRepository<Movement, Long> {
    List<Movement> findByAssetOrderByMovementDateAsc(Asset asset);
    List<Movement> findByAssetAndMovementDateOrderByMovementDateAsc(Asset asset, LocalDate date);
    List<Movement> findByMovementDateOrderByMovementDateAsc(LocalDate date);

    @Query("SELECT DISTINCT m.asset FROM Movement m")
    List<Asset> findDistinctAssets();

    List<Movement> findAllByOrderByMovementDateAsc();

    @Query("SELECT m FROM Movement m WHERE m.asset = :asset AND m.movementDate <= :date ORDER BY m.movementDate ASC")
    List<Movement> findByAssetAndDateUpTo(Asset asset, LocalDate date);
}
