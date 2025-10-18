package com.whitelilly.sanjeevani.modules.gamification.repository;

import com.whitelilly.sanjeevani.modules.gamification.model.entity.Reward;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface RewardRepository extends JpaRepository<Reward, Long> {
    List<Reward> findByIsActiveTrue();
    List<Reward> findByCategoryAndIsActiveTrue(String category);
}
