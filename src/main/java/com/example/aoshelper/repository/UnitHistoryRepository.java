package com.example.aoshelper.repository;

import com.example.aoshelper.domain.UnitHistory;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface UnitHistoryRepository extends JpaRepository<UnitHistory, Long> {
    List<UnitHistory> findByUnitIdOrderByChangedAtDesc(Long unitId);
    List<UnitHistory> findAllByOrderByChangedAtDesc();
}
