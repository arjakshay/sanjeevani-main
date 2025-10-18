package com.whitelilly.sanjeevani.modules.gamification.repository;

import com.whitelilly.sanjeevani.modules.gamification.model.entity.Achievement;
import com.whitelilly.sanjeevani.modules.user.model.entity.Patient;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface AchievementRepository extends JpaRepository<Achievement, Long> {
    List<Achievement> findByPatient(Patient patient);
    boolean existsByPatientAndType(Patient patient, Achievement.AchievementType type);
}