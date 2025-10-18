// modules/health/repository/MedicationRepository.java - Add these methods
package com.whitelilly.sanjeevani.modules.health.repository;

import com.whitelilly.sanjeevani.modules.health.model.entity.Medication;
import com.whitelilly.sanjeevani.modules.user.model.entity.Patient;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface MedicationRepository extends JpaRepository<Medication, Long> {

    List<Medication> findByPatient(Patient patient);

    Page<Medication> findByPatient(Patient patient, Pageable pageable);

    List<Medication> findByPatientAndIsActiveTrue(Patient patient);

    @Query("SELECT m FROM Medication m WHERE m.patient = :patient AND m.isActive = true")
    List<Medication> findActiveMedicationsByPatient(@Param("patient") Patient patient);

    // New methods for pharma analytics
    List<Medication> findByDrugNameAndIsActiveTrue(String drugName);

    List<Medication> findByPharmaCompanyAndIsActiveTrue(String companyName);

    @Query("SELECT m FROM Medication m WHERE m.patient = :patient AND m.isActive = true AND " +
            "(:drugName IS NULL OR m.drugName LIKE %:drugName%)")
    List<Medication> findByPatientAndDrugNameContaining(@Param("patient") Patient patient,
                                                        @Param("drugName") String drugName);

    @Query("SELECT COUNT(m) FROM Medication m WHERE m.pharmaCompany = :companyName AND m.isActive = true")
    Long countActiveMedicationsByPharmaCompany(@Param("companyName") String companyName);
}