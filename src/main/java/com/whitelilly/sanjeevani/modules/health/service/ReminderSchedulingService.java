package com.whitelilly.sanjeevani.modules.health.service;

import com.whitelilly.sanjeevani.modules.health.model.entity.Medication;
import com.whitelilly.sanjeevani.modules.health.model.entity.MedicationReminder;
import com.whitelilly.sanjeevani.modules.health.repository.MedicationReminderRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class ReminderSchedulingService {

    private final MedicationReminderRepository reminderRepository;
    private final MedicationReminderService reminderService;

    @Transactional
    public void scheduleRemindersForMedication(Medication medication) {
        // Cancel existing reminders first
        cancelRemindersForMedication(medication.getId());

        // Schedule for next 7 days
        for (int i = 0; i < 7; i++) {
            LocalDate scheduleDate = LocalDate.now().plusDays(i);

            // Skip if before start date or after end date
            if (scheduleDate.isBefore(medication.getStartDate()) ||
                    (medication.getEndDate() != null && scheduleDate.isAfter(medication.getEndDate()))) {
                continue;
            }

            MedicationReminder reminder = new MedicationReminder();
            reminder.setMedication(medication);
            reminder.setScheduledTime(LocalDateTime.of(scheduleDate,
                    medication.getIntakeTime().minusMinutes(medication.getReminderMinutesBefore())));
            reminder.setChannel(medication.getReminderChannel().name());
            reminder.setRecipient(medication.getPatient().getUser().getEmail());

            reminderRepository.save(reminder);
        }

        log.info("Scheduled reminders for medication: {} for patient: {}",
                medication.getDrugName(), medication.getPatient().getUser().getEmail());
    }

    @Transactional
    public void cancelRemindersForMedication(Long medicationId) {
        List<MedicationReminder> futureReminders = reminderRepository
                .findFutureRemindersForMedication(medicationId, LocalDateTime.now());

        for (MedicationReminder reminder : futureReminders) {
            reminder.setStatus(MedicationReminder.ReminderStatus.CANCELLED);
        }

        reminderRepository.saveAll(futureReminders);
        log.info("Cancelled {} reminders for medication ID: {}", futureReminders.size(), medicationId);
    }

    // Check for due reminders every minute
    @Scheduled(fixedRate = 60000) // 1 minute
    @Transactional
    public void processDueReminders() {
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime windowStart = now.minusMinutes(5); // Check last 5 minutes too
        LocalDateTime windowEnd = now.plusMinutes(5);    // And next 5 minutes

        List<MedicationReminder> dueReminders = reminderRepository
                .findPendingRemindersInRange(windowStart, windowEnd);

        for (MedicationReminder reminder : dueReminders) {
            try {
                reminderService.sendReminder(reminder);
                log.info("Sent reminder for medication: {}",
                        reminder.getMedication().getDrugName());
            } catch (Exception e) {
                log.error("Failed to send reminder: {}", reminder.getId(), e);
                reminder.setStatus(MedicationReminder.ReminderStatus.FAILED);
                reminderRepository.save(reminder);
            }
        }
    }
}