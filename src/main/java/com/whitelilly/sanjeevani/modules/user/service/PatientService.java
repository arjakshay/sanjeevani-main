package com.whitelilly.sanjeevani.modules.user.service;

import com.whitelilly.sanjeevani.common.exceptions.BusinessException;
import com.whitelilly.sanjeevani.modules.user.model.dto.PatientDTO;
import com.whitelilly.sanjeevani.modules.user.model.entity.Patient;
import com.whitelilly.sanjeevani.modules.user.repository.PatientRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class PatientService {
    private final PatientRepository patientRepository;

    public Patient findById(Long id) {
        return patientRepository.findById(id)
                .orElseThrow(() -> new BusinessException("Patient not found with id: " + id));
    }

    public Patient findByUserId(Long userId) {
        return patientRepository.findByUserId(userId)
                .orElseThrow(() -> new BusinessException("Patient not found for user id: " + userId));
    }

    public PatientDTO getPatientProfile(Long patientId) {
        Patient patient = findById(patientId);
        return new PatientDTO(patient);
    }

    public PatientDTO updatePatientProfile(Long patientId, Patient updatedPatient) {
        Patient existingPatient = findById(patientId);

        // Update fields
        if (updatedPatient.getBloodGroup() != null) {
            existingPatient.setBloodGroup(updatedPatient.getBloodGroup());
        }
        if (updatedPatient.getKnownAllergies() != null) {
            existingPatient.setKnownAllergies(updatedPatient.getKnownAllergies());
        }
        if (updatedPatient.getEmergencyContactName() != null) {
            existingPatient.setEmergencyContactName(updatedPatient.getEmergencyContactName());
        }
        if (updatedPatient.getEmergencyContactPhone() != null) {
            existingPatient.setEmergencyContactPhone(updatedPatient.getEmergencyContactPhone());
        }
        if (updatedPatient.getAge() != null) {
            existingPatient.setAge(updatedPatient.getAge());
        }
        if (updatedPatient.getHeight() != null) {
            existingPatient.setHeight(updatedPatient.getHeight());
        }
        if (updatedPatient.getWeight() != null) {
            existingPatient.setWeight(updatedPatient.getWeight());
        }

        Patient savedPatient = patientRepository.save(existingPatient);
        return new PatientDTO(savedPatient);
    }
}
