package com.example.aoshelper.repository;

import com.example.aoshelper.domain.BattleTactic;
import com.example.aoshelper.domain.BattleTacticTier;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface BattleTacticRepository extends JpaRepository<BattleTactic, Long> {
    List<BattleTactic> findByCardNumberOrderByTier(int cardNumber);
    List<BattleTactic> findAllByOrderByCardNumberAscTierAsc();
}
