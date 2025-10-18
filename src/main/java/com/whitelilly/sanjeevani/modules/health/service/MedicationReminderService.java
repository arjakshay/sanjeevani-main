// modules/health/service/MedicationReminderService.java
package com.whitelilly.sanjeevani.modules.health.service;

import com.whitelilly.sanjeevani.modules.health.model.entity.Medication; // ADD THIS IMPORT
import com.whitelilly.sanjeevani.modules.health.model.entity.MedicationReminder;
import com.whitelilly.sanjeevani.modules.health.repository.MedicationReminderRepository;
import com.whitelilly.sanjeevani.modules.notification.service.EmailService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Slf4j
public class MedicationReminderService {

    private final MedicationReminderRepository reminderRepository;
    private final EmailService emailService;
    private final SmsService smsService;

    @Transactional
    public void sendReminder(MedicationReminder reminder) {
        Medication medication = reminder.getMedication(); // Now this should work
        var patient = medication.getPatient();
        var user = patient.getUser();

        String message = String.format(
                "💊 Medication Reminder: Take %s %s at %s. %s",
                medication.getDosage(),
                medication.getDrugName(),
                medication.getIntakeTime().format(java.time.format.DateTimeFormatter.ofPattern("hh:mm a")),
                medication.getInstructions() != null ? "Instructions: " + medication.getInstructions() : ""
        );

        try {
            // Send based on channel
            switch (medication.getReminderChannel()) {
                case EMAIL:
                    sendEmailReminder(user.getEmail(), user.getName(), message, medication);
                    break;
                case SMS:
                    if (user.getPhoneNumber() != null) {
                        sendSmsReminder(user.getPhoneNumber(), message);
                    }
                    break;
                case BOTH:
                    sendEmailReminder(user.getEmail(), user.getName(), message, medication);
                    if (user.getPhoneNumber() != null) {
                        sendSmsReminder(user.getPhoneNumber(), message);
                    }
                    break;
            }

            // Update reminder status
            reminder.setSentTime(java.time.LocalDateTime.now());
            reminder.setStatus(MedicationReminder.ReminderStatus.SENT);
            reminderRepository.save(reminder);

            // Update medication last reminder sent
            medication.setLastReminderSent(java.time.LocalDateTime.now());
            medication.setReminderSentCount(medication.getReminderSentCount() + 1);

        } catch (Exception e) {
            log.error("Failed to send reminder for medication: {}", medication.getDrugName(), e);
            reminder.setStatus(MedicationReminder.ReminderStatus.FAILED);
            reminderRepository.save(reminder);
            throw e;
        }
    }

    private void sendEmailReminder(String email, String name, String message, Medication medication) {
        String subject = "💊 Sanjeevani Medication Reminder: " + medication.getDrugName();

        String htmlContent = String.format("""
            <!DOCTYPE html>
            <html>
            <head>
                <style>
                    body { font-family: Arial, sans-serif; line-height: 1.6; color: #333; }
                    .container { max-width: 600px; margin: 0 auto; padding: 20px; }
                    .header { background: linear-gradient(135deg, #667eea 0%%, #764ba2 100%%); color: white; padding: 20px; text-align: center; border-radius: 10px 10px 0 0; }
                    .content { background: #f9f9f9; padding: 30px; border-radius: 0 0 10px 10px; }
                    .medication-card { background: white; border-left: 4px solid #667eea; padding: 15px; margin: 15px 0; border-radius: 5px; }
                    .urgent { background: #fff3cd; border-left: 4px solid #ffc107; }
                </style>
            </head>
            <body>
                <div class="container">
                    <div class="header">
                        <h1>💊 Medication Reminder</h1>
                    </div>
                    <div class="content">
                        <h2>Hello %s,</h2>
                        <p>It's time for your medication!</p>
                       \s
                        <div class="medication-card">
                            <h3>%s</h3>
                            <p><strong>Dosage:</strong> %s</p>
                            <p><strong>Time:</strong> %s</p>
                            <p><strong>Instructions:</strong> %s</p>
                        </div>
                       \s
                        <p>Don't forget to mark this medication as taken in your Sanjeevani app!</p>
                        <br>
                        <p>Stay healthy,<br>The Sanjeevani Team</p>
                    </div>
                </div>
            </body>
            </html>
           \s""", name, medication.getDrugName(), medication.getDosage(),
                medication.getIntakeTime().format(java.time.format.DateTimeFormatter.ofPattern("hh:mm a")),
                medication.getInstructions() != null ? medication.getInstructions() : "Take as directed");

        emailService.sendMedicationReminderEmail(email, subject, htmlContent);
    }

    private void sendSmsReminder(String phoneNumber, String message) {
        // This would integrate with SMS gateway like Twilio, MSG91, etc.
        smsService.sendSms(phoneNumber, message);
    }
}