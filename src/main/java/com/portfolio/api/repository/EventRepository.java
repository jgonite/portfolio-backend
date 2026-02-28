package com.portfolio.api.repository;

import com.portfolio.api.entity.Asset;
import com.portfolio.api.entity.Event;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

@Repository
public interface EventRepository extends JpaRepository<Event, Long> {
    List<Event> findByAssetOrderByEventDateAsc(Asset asset);
    List<Event> findByEventDateOrderByEventDateAsc(LocalDate date);
    List<Event> findAllByOrderByEventDateAsc();
}
