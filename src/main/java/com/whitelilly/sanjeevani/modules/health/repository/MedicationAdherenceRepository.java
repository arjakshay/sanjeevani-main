// modules/health/repository/MedicationAdherenceRepository.java
package com.whitelilly.sanjeevani.modules.health.repository;

import com.whitelilly.sanjeevani.modules.health.model.entity.Medication;
import com.whitelilly.sanjeevani.modules.health.model.entity.MedicationAdherence;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.Optional;

@Repository
public interface MedicationAdherenceRepository extends JpaRepository<MedicationAdherence, Long> {

    Optional<MedicationAdherence> findByMedicationAndScheduledDate(Medication medication, LocalDate scheduledDate);

    Long countByMedicationAndTakenTrue(Medication medication);

    Long countByMedicationAndScheduledDateBetweenAndTakenTrue(
            Medication medication, LocalDate startDate, LocalDate endDate);

    @Query("SELECT COUNT(ma) FROM MedicationAdherence ma WHERE ma.medication = :medication AND ma.taken = true")
    Long countTakenDoses(@Param("medication") Medication medication);
}
