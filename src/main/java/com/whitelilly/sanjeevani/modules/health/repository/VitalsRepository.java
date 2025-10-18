package com.whitelilly.sanjeevani.modules.health.repository;

import com.whitelilly.sanjeevani.modules.health.model.entity.Medication;
import com.whitelilly.sanjeevani.modules.health.model.entity.Vitals;
import com.whitelilly.sanjeevani.modules.user.model.entity.Patient;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface VitalsRepository extends JpaRepository<Vitals, Long> {
    List<Vitals> findByPatientOrderByRecordedAtDesc(Patient patient);

    @Query("SELECT v FROM Vitals v WHERE v.patient = :patient AND v.recordedAt >= :startDate ORDER BY v.recordedAt DESC")
    List<Vitals> findRecentVitals(@Param("patient") Patient patient, @Param("startDate") LocalDateTime startDate);

    @Query("SELECT v FROM Vitals v WHERE v.patient = :patient AND v.bloodSugar IS NOT NULL ORDER BY v.recordedAt DESC LIMIT 1")
    Vitals findLatestBloodSugar(@Param("patient") Patient patient);

    @Query("SELECT v FROM Vitals v WHERE v.patient = :patient AND v.systolic IS NOT NULL ORDER BY v.recordedAt DESC LIMIT 1")
    Vitals findLatestBloodPressure(@Param("patient") Patient patient);

    @Query("SELECT m FROM Medication m WHERE m.patient = :patient AND m.isActive = true ORDER BY m.intakeTime")
    List<Medication> findActiveMedicationsByPatient(@Param("patient") Patient patient);
}