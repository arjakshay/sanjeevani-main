package com.whitelilly.sanjeevani.modules.health.repository;

import com.whitelilly.sanjeevani.modules.health.model.entity.MedicationReminder;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface MedicationReminderRepository extends JpaRepository<MedicationReminder, Long> {

    List<MedicationReminder> findByStatusOrderByScheduledTimeAsc(MedicationReminder.ReminderStatus status);

    @Query("SELECT mr FROM MedicationReminder mr WHERE mr.scheduledTime BETWEEN :start AND :end AND mr.status = 'PENDING'")
    List<MedicationReminder> findPendingRemindersInRange(@Param("start") LocalDateTime start,
                                                         @Param("end") LocalDateTime end);

    @Query("SELECT mr FROM MedicationReminder mr WHERE mr.medication.id = :medicationId AND mr.scheduledTime >= :date")
    List<MedicationReminder> findFutureRemindersForMedication(@Param("medicationId") Long medicationId,
                                                              @Param("date") LocalDateTime date);
}