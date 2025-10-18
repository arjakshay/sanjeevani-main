package com.whitelilly.sanjeevani.modules.health.service;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Service
@Slf4j
public class SmsService {

    public void sendSms(String phoneNumber, String message) {
        // TODO: Integrate with SMS gateway (Twilio, MSG91, etc.)
        log.info("📱 SMS would be sent to {}: {}", phoneNumber, message);
        // For now, just log the message
    }

    public void sendMedicationReminderSms(String phoneNumber, String medicationName, String dosage, String time) {
        String message = String.format(
                "💊 Sanjeevani Reminder: Take %s of %s at %s. Reply TAKEN when done.",
                dosage, medicationName, time
        );
        sendSms(phoneNumber, message);
    }
}
