// modules/health/service/MedicationService.java
package com.whitelilly.sanjeevani.modules.health.service;

import com.whitelilly.sanjeevani.common.exceptions.BusinessException;
import com.whitelilly.sanjeevani.modules.health.model.dto.*;
import com.whitelilly.sanjeevani.modules.health.model.entity.Medication;
import com.whitelilly.sanjeevani.modules.health.model.entity.MedicationAdherence;
import com.whitelilly.sanjeevani.modules.health.repository.MedicationRepository;
import com.whitelilly.sanjeevani.modules.health.repository.MedicationAdherenceRepository;
import com.whitelilly.sanjeevani.modules.user.model.entity.Patient;
import com.whitelilly.sanjeevani.modules.user.service.PatientService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.*;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class MedicationService {
    private final MedicationRepository medicationRepository;
    private final MedicationAdherenceRepository adherenceRepository;
    private final PatientService patientService;
    private final HealthLogService healthLogService;
    private final ReminderSchedulingService reminderSchedulingService;
    private final PharmaAnalyticsService pharmaAnalyticsService;
    private final DrugInteractionService drugInteractionService;

    @Transactional
    public MedicationDTO addMedication(Long patientId, CreateMedicationRequest request) {
        Patient patient = patientService.findById(patientId);

        // Check for drug interactions with existing medications
        List<Medication> currentMedications = medicationRepository.findByPatientAndIsActiveTrue(patient);
        DrugInteractionCheck interactionCheck = drugInteractionService.checkInteractions(
                request.getDrugName(), request.getDosage(), currentMedications);

        if (interactionCheck.hasCriticalInteractions()) {
            throw new BusinessException("Critical drug interactions detected: " +
                    interactionCheck.getCriticalInteractions());
        }

        Medication medication = new Medication();
        medication.setPatient(patient);
        medication.setDrugName(request.getDrugName());
        medication.setBrandName(request.getBrandName());
        medication.setGenericName(request.getGenericName());
        medication.setDosage(request.getDosage());
        medication.setDosageForm(request.getDosageForm());
        medication.setStrength(request.getStrength());
        medication.setIntakeTime(request.getIntakeTime());
        medication.setFrequency(request.getFrequency());
        medication.setStartDate(request.getStartDate());
        medication.setEndDate(request.getEndDate());
        medication.setInstructions(request.getInstructions());
        medication.setRemindersEnabled(request.isRemindersEnabled());
        medication.setReminderMinutesBefore(request.getReminderMinutesBefore());
        medication.setReminderChannel(request.getReminderChannel());
        medication.setPrescribingPhysician(request.getPrescribingPhysician());
        medication.setPrescriptionDate(request.getPrescriptionDate());
        medication.setRefillsRemaining(request.getRefillsRemaining());
        medication.setPharmaCompany(request.getPharmaCompany());
        medication.setNdcCode(request.getNdcCode());
        medication.setActive(true);
        medication.setAdherenceThreshold(80.0); // Default adherence threshold

        Medication savedMedication = medicationRepository.save(medication);

        // Initialize adherence tracking
        initializeAdherenceTracking(savedMedication);

        // Schedule reminders
        if (medication.isRemindersEnabled()) {
            reminderSchedulingService.scheduleRemindersForMedication(savedMedication);
        }

        // Log prescription for analytics
        pharmaAnalyticsService.trackPrescription(
                savedMedication,
                "NEW_PRESCRIPTION",
                patient.getDemographicData()
        );

        log.info("New medication added: {} for patient {}", savedMedication.getDrugName(), patientId);
        return new MedicationDTO(savedMedication);
    }

    @Transactional
    public MedicationDTO updateMedication(Long medicationId, UpdateMedicationRequest request) {
        Medication existing = medicationRepository.findById(medicationId)
                .orElseThrow(() -> new BusinessException("Medication not found"));

        // Track changes for audit
        Map<String, Object> changes = new HashMap<>();

        if (request.getDrugName() != null && !request.getDrugName().equals(existing.getDrugName())) {
            changes.put("drugName", Map.of("old", existing.getDrugName(), "new", request.getDrugName()));
            existing.setDrugName(request.getDrugName());
        }
        if (request.getDosage() != null && !request.getDosage().equals(existing.getDosage())) {
            changes.put("dosage", Map.of("old", existing.getDosage(), "new", request.getDosage()));
            existing.setDosage(request.getDosage());
        }
        if (request.getIntakeTime() != null && !request.getIntakeTime().equals(existing.getIntakeTime())) {
            changes.put("intakeTime", Map.of("old", existing.getIntakeTime(), "new", request.getIntakeTime()));
            existing.setIntakeTime(request.getIntakeTime());
        }
        if (request.getFrequency() != null && request.getFrequency() != existing.getFrequency()) {
            changes.put("frequency", Map.of("old", existing.getFrequency(), "new", request.getFrequency()));
            existing.setFrequency(request.getFrequency());
        }
        if (request.getInstructions() != null && !request.getInstructions().equals(existing.getInstructions())) {
            existing.setInstructions(request.getInstructions());
        }
        if (request.getStartDate() != null && !request.getStartDate().equals(existing.getStartDate())) {
            existing.setStartDate(request.getStartDate());
        }
        if (request.getEndDate() != null && !Objects.equals(request.getEndDate(), existing.getEndDate())) {
            existing.setEndDate(request.getEndDate());
        }
        if (request.getRefillsRemaining() != null && !request.getRefillsRemaining().equals(existing.getRefillsRemaining())) {
            existing.setRefillsRemaining(request.getRefillsRemaining());
        }

        Medication saved = medicationRepository.save(existing);

        // Log significant changes for pharma analytics
        if (!changes.isEmpty()) {
            pharmaAnalyticsService.trackMedicationUpdate(saved, changes, "DOSAGE_CHANGE");
        }

        return new MedicationDTO(saved);
    }

    public List<MedicationDTO> getPatientMedications(Long patientId) {
        Patient patient = patientService.findById(patientId);
        List<Medication> medications = medicationRepository.findByPatient(patient);
        return medications.stream()
                .map(MedicationDTO::new)
                .collect(Collectors.toList());
    }

    public Page<MedicationDTO> getPatientMedicationsPaginated(Long patientId, Pageable pageable) {
        Patient patient = patientService.findById(patientId);
        Page<Medication> medications = medicationRepository.findByPatient(patient, pageable);
        return medications.map(MedicationDTO::new);
    }

    public List<MedicationDTO> getActiveMedications(Long patientId) {
        Patient patient = patientService.findById(patientId);
        List<Medication> medications = medicationRepository.findByPatientAndIsActiveTrue(patient);
        return medications.stream()
                .map(MedicationDTO::new)
                .collect(Collectors.toList());
    }

    public List<TodaysMedicationDTO> getTodaysMedications(Long patientId) {
        Patient patient = patientService.findById(patientId);
        LocalDate today = LocalDate.now();

        List<Medication> medications = medicationRepository.findActiveMedicationsByPatient(patient);

        return medications.stream()
                .filter(med -> isMedicationScheduledForToday(med, today))
                .map(med -> {
                    boolean taken = isMedicationTakenToday(med, today);
                    LocalDateTime takenTime = getTodayIntakeTime(med, today);
                    return new TodaysMedicationDTO(
                            new MedicationDTO(med),
                            taken,
                            takenTime,
                            calculateNextIntakeTime(med, today)
                    );
                })
                .collect(Collectors.toList());
    }

    public MedicationAdherenceDTO getMedicationAdherence(Long medicationId) {
        Medication medication = medicationRepository.findById(medicationId)
                .orElseThrow(() -> new BusinessException("Medication not found"));

        LocalDate startDate = medication.getStartDate();
        LocalDate endDate = medication.getEndDate() != null ?
                medication.getEndDate() : LocalDate.now();

        long totalDays = ChronoUnit.DAYS.between(startDate, endDate) + 1;
        long scheduledDays = calculateScheduledDays(medication, startDate, endDate);
        long takenDays = adherenceRepository.countByMedicationAndTakenTrue(medication);

        double adherenceRate = scheduledDays > 0 ? (takenDays * 100.0) / scheduledDays : 0.0;
        boolean meetsThreshold = adherenceRate >= medication.getAdherenceThreshold();

        return MedicationAdherenceDTO.builder()
                .medicationId(medicationId)
                .medicationName(medication.getDrugName())
                .startDate(startDate)
                .endDate(endDate)
                .totalDays(totalDays)
                .scheduledDays(scheduledDays)
                .takenDays(takenDays)
                .adherenceRate(adherenceRate)
                .adherenceThreshold(medication.getAdherenceThreshold())
                .meetsThreshold(meetsThreshold)
                .lastCalculated(LocalDateTime.now())
                .build();
    }

    public PatientAdherenceReportDTO getPatientAdherenceReport(Long patientId, LocalDate startDate, LocalDate endDate) {
        Patient patient = patientService.findById(patientId);
        List<Medication> medications = medicationRepository.findByPatientAndIsActiveTrue(patient);

        List<MedicationAdherenceDTO> medicationAdherence = medications.stream()
                .map(med -> getMedicationAdherenceForPeriod(med, startDate, endDate))
                .collect(Collectors.toList());

        double overallAdherence = medicationAdherence.stream()
                .mapToDouble(MedicationAdherenceDTO::getAdherenceRate)
                .average()
                .orElse(0.0);

        return PatientAdherenceReportDTO.builder()
                .patientId(patientId)
                .patientName(patient.getUser().getFullName())
                .startDate(startDate)
                .endDate(endDate)
                .overallAdherenceRate(overallAdherence)
                .medicationAdherence(medicationAdherence)
                .generatedAt(LocalDateTime.now())
                .build();
    }

    @Transactional
    public void deleteMedication(Long medicationId) {
        Medication medication = medicationRepository.findById(medicationId)
                .orElseThrow(() -> new BusinessException("Medication not found"));

        medication.setActive(false);
        medication.setEndDate(LocalDate.now());
        Medication saved = medicationRepository.save(medication);

        // Cancel any pending reminders
        reminderSchedulingService.cancelRemindersForMedication(medicationId);

        // Track discontinuation for analytics
        pharmaAnalyticsService.trackPrescription(
                saved,
                "DISCONTINUED",
                medication.getPatient().getDemographicData()
        );

        log.info("Medication discontinued: {} for patient {}", medication.getDrugName(), medication.getPatient().getId());
    }

    @Transactional
    public TodaysMedicationDTO markMedicationAsTaken(Long medicationId) {
        return markMedicationAsTaken(medicationId, LocalDateTime.now());
    }

    @Transactional
    public TodaysMedicationDTO markMedicationAsTaken(Long medicationId, LocalDateTime takenAt) {
        Medication medication = medicationRepository.findById(medicationId)
                .orElseThrow(() -> new BusinessException("Medication not found"));

        LocalDate today = takenAt.toLocalDate();

        medication.setLastTakenAt(takenAt);

        // Add to taken dates set
        if (medication.getTakenDates() == null) {
            medication.setTakenDates(new HashSet<>());
        }
        medication.getTakenDates().add(today);

        Medication saved = medicationRepository.save(medication);

        // Record adherence
        recordAdherenceEvent(saved, today, true, takenAt);

        // Log the action for gamification
        healthLogService.logAction(
                medication.getPatient(),
                com.whitelilly.sanjeevani.modules.health.model.entity.HealthLog.ActionType.MEDICATION_TAKEN,
                "Taken medication: " + medication.getDrugName()
        );

        // Track intake for pharma analytics
        pharmaAnalyticsService.trackMedicationIntake(
                saved,
                takenAt,
                medication.getPatient().getDemographicData()
        );

        return new TodaysMedicationDTO(
                new MedicationDTO(saved),
                true,
                saved.getLastTakenAt(),
                calculateNextIntakeTime(saved, today)
        );
    }

    @Transactional
    public TodaysMedicationDTO markMedicationAsNotTaken(Long medicationId) {
        Medication medication = medicationRepository.findById(medicationId)
                .orElseThrow(() -> new BusinessException("Medication not found"));

        LocalDate today = LocalDate.now();

        // Remove from taken dates
        if (medication.getTakenDates() != null) {
            medication.getTakenDates().remove(today);
        }

        // If last taken was today, clear lastTakenAt
        if (medication.getLastTakenAt() != null &&
                medication.getLastTakenAt().toLocalDate().equals(today)) {
            medication.setLastTakenAt(null);
        }

        Medication saved = medicationRepository.save(medication);

        // Record non-adherence
        recordAdherenceEvent(saved, today, false, null);

        return new TodaysMedicationDTO(
                new MedicationDTO(saved),
                false,
                null,
                calculateNextIntakeTime(saved, today)
        );
    }

    @Transactional
    public void toggleReminders(Long medicationId, boolean enabled) {
        Medication medication = medicationRepository.findById(medicationId)
                .orElseThrow(() -> new BusinessException("Medication not found"));

        medication.setRemindersEnabled(enabled);
        medicationRepository.save(medication);

        if (enabled) {
            reminderSchedulingService.scheduleRemindersForMedication(medication);
        } else {
            reminderSchedulingService.cancelRemindersForMedication(medicationId);
        }
    }

    public MedicationDTO updateReminderSettings(Long medicationId, boolean remindersEnabled,
                                                int reminderMinutesBefore,
                                                Medication.ReminderChannel reminderChannel) {
        Medication medication = medicationRepository.findById(medicationId)
                .orElseThrow(() -> new BusinessException("Medication not found"));

        medication.setRemindersEnabled(remindersEnabled);
        medication.setReminderMinutesBefore(reminderMinutesBefore);
        medication.setReminderChannel(reminderChannel);

        Medication saved = medicationRepository.save(medication);

        // Reschedule reminders if enabled
        if (remindersEnabled) {
            reminderSchedulingService.scheduleRemindersForMedication(saved);
        } else {
            reminderSchedulingService.cancelRemindersForMedication(medicationId);
        }

        return new MedicationDTO(saved);
    }

    // Pharma-specific analytics methods
    public PharmaAdherenceSummaryDTO getPharmaAdherenceSummary(String drugName, LocalDate startDate, LocalDate endDate) {
        List<Medication> medications = medicationRepository.findByDrugNameAndActiveTrue(drugName);

        Map<String, DemographicAdherenceDTO> adherenceByDemographic = new HashMap<>();
        double totalAdherence = 0;
        int totalPatients = 0;

        for (Medication medication : medications) {
            MedicationAdherenceDTO adherence = getMedicationAdherenceForPeriod(medication, startDate, endDate);
            String demographicKey = medication.getPatient().getDemographicGroup();

            adherenceByDemographic
                    .computeIfAbsent(demographicKey, k -> new DemographicAdherenceDTO())
                    .addAdherenceData(adherence.getAdherenceRate());

            totalAdherence += adherence.getAdherenceRate();
            totalPatients++;
        }

        return PharmaAdherenceSummaryDTO.builder()
                .drugName(drugName)
                .startDate(startDate)
                .endDate(endDate)
                .totalPatients(totalPatients)
                .averageAdherenceRate(totalPatients > 0 ? totalAdherence / totalPatients : 0)
                .adherenceByDemographic(adherenceByDemographic)
                .build();
    }

    public List<MedicationDTO> getMedicationsByPharmaCompany(String companyName) {
        List<Medication> medications = medicationRepository.findByPharmaCompanyAndActiveTrue(companyName);
        return medications.stream()
                .map(MedicationDTO::new)
                .collect(Collectors.toList());
    }

    // Private helper methods
    private void initializeAdherenceTracking(Medication medication) {
        LocalDate currentDate = medication.getStartDate();
        LocalDate endDate = medication.getEndDate() != null ? medication.getEndDate() : LocalDate.now();

        while (!currentDate.isAfter(endDate)) {
            if (isMedicationScheduledForDate(medication, currentDate)) {
                MedicationAdherence adherence = new MedicationAdherence();
                adherence.setMedication(medication);
                adherence.setScheduledDate(currentDate);
                adherence.setTaken(false);
                adherenceRepository.save(adherence);
            }
            currentDate = currentDate.plusDays(1);
        }
    }

    private void recordAdherenceEvent(Medication medication, LocalDate date, boolean taken, LocalDateTime takenTime) {
        Optional<MedicationAdherence> existing = adherenceRepository.findByMedicationAndScheduledDate(medication, date);

        MedicationAdherence adherence = existing.orElse(new MedicationAdherence());
        adherence.setMedication(medication);
        adherence.setScheduledDate(date);
        adherence.setTaken(taken);
        adherence.setActualIntakeTime(takenTime);
        adherence.setRecordedAt(LocalDateTime.now());

        adherenceRepository.save(adherence);
    }

    private boolean isMedicationScheduledForToday(Medication medication, LocalDate today) {
        return isMedicationScheduledForDate(medication, today);
    }

    private boolean isMedicationScheduledForDate(Medication medication, LocalDate date) {
        if (date.isBefore(medication.getStartDate()) ||
                (medication.getEndDate() != null && date.isAfter(medication.getEndDate()))) {
            return false;
        }

        switch (medication.getFrequency()) {
            case DAILY:
                return true;
            case WEEKLY:
                return date.getDayOfWeek() == medication.getStartDate().getDayOfWeek();
            case BI_WEEKLY:
                long weeksBetween = ChronoUnit.WEEKS.between(medication.getStartDate(), date);
                return weeksBetween % 2 == 0;
            case MONTHLY:
                return date.getDayOfMonth() == medication.getStartDate().getDayOfMonth();
            case AS_NEEDED:
                return false; // PRN medications don't have scheduled doses
            default:
                return true;
        }
    }

    private boolean isMedicationTakenToday(Medication medication, LocalDate today) {
        if (medication.getLastTakenAt() == null) {
            return false;
        }
        return medication.getLastTakenAt().toLocalDate().equals(today) ||
                (medication.getTakenDates() != null && medication.getTakenDates().contains(today));
    }

    private LocalDateTime getTodayIntakeTime(Medication medication, LocalDate today) {
        if (medication.getLastTakenAt() != null &&
                medication.getLastTakenAt().toLocalDate().equals(today)) {
            return medication.getLastTakenAt();
        }
        return null;
    }

    private LocalDateTime calculateNextIntakeTime(Medication medication, LocalDate today) {
        // Implementation for calculating next intake time based on frequency
        // This is a simplified version
        return today.atTime(medication.getIntakeTime()).plusDays(1);
    }

    private long calculateScheduledDays(Medication medication, LocalDate start, LocalDate end) {
        long scheduledDays = 0;
        LocalDate current = start;

        while (!current.isAfter(end)) {
            if (isMedicationScheduledForDate(medication, current)) {
                scheduledDays++;
            }
            current = current.plusDays(1);
        }

        return scheduledDays;
    }

    private MedicationAdherenceDTO getMedicationAdherenceForPeriod(Medication medication, LocalDate startDate, LocalDate endDate) {
        long scheduledDays = calculateScheduledDays(medication, startDate, endDate);
        long takenDays = adherenceRepository.countByMedicationAndScheduledDateBetweenAndTakenTrue(
                medication, startDate, endDate);

        double adherenceRate = scheduledDays > 0 ? (takenDays * 100.0) / scheduledDays : 0.0;

        return MedicationAdherenceDTO.builder()
                .medicationId(medication.getId())
                .medicationName(medication.getDrugName())
                .startDate(startDate)
                .endDate(endDate)
                .scheduledDays(scheduledDays)
                .takenDays(takenDays)
                .adherenceRate(adherenceRate)
                .adherenceThreshold(medication.getAdherenceThreshold())
                .meetsThreshold(adherenceRate >= medication.getAdherenceThreshold())
                .lastCalculated(LocalDateTime.now())
                .build();
    }
}