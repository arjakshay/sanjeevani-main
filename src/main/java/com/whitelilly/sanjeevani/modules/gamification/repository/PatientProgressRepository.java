package com.whitelilly.sanjeevani.modules.gamification.repository;

import com.whitelilly.sanjeevani.modules.gamification.model.entity.PatientProgress;
import com.whitelilly.sanjeevani.modules.user.model.entity.Patient;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface PatientProgressRepository extends JpaRepository<PatientProgress, Long> {
    Optional<PatientProgress> findByPatient(Patient patient);
    Optional<PatientProgress> findByPatientId(Long patientId);
}