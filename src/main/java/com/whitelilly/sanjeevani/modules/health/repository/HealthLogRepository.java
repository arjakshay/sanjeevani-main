package com.whitelilly.sanjeevani.modules.health.repository;

import com.whitelilly.sanjeevani.modules.health.model.entity.HealthLog;
import com.whitelilly.sanjeevani.modules.user.model.entity.Patient;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

@Repository
public interface HealthLogRepository extends JpaRepository<HealthLog, Long> {

    @Query("SELECT COUNT(hl) FROM HealthLog hl WHERE hl.patient = :patient AND hl.actionType = 'MEDICATION_TAKEN' AND DATE(hl.createdAt) = :date")
    int countMedicationsTakenOnDate(@Param("patient") Patient patient, @Param("date") LocalDate date);

    List<HealthLog> findByPatientOrderByCreatedAtDesc(Patient patient);
}
