package com.whitelilly.sanjeevani.modules.user.service;

import com.whitelilly.sanjeevani.common.exceptions.BusinessException;
import com.whitelilly.sanjeevani.modules.user.model.dto.DoctorDTO;
import com.whitelilly.sanjeevani.modules.user.model.entity.Doctor;
import com.whitelilly.sanjeevani.modules.user.repository.DoctorRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class DoctorService {
    private final DoctorRepository doctorRepository;

    public Doctor findById(Long id) {
        return doctorRepository.findById(id)
                .orElseThrow(() -> new BusinessException("Doctor not found with id: " + id));
    }

    public Doctor findByUserId(Long userId) {
        return doctorRepository.findByUserId(userId)
                .orElseThrow(() -> new BusinessException("Doctor not found for user id: " + userId));
    }

    public DoctorDTO getDoctorProfile(Long doctorId) {
        Doctor doctor = findById(doctorId);
        return new DoctorDTO(doctor);
    }

    public DoctorDTO getDoctorProfileByUserId(Long userId) {
        Doctor doctor = findByUserId(userId);
        return new DoctorDTO(doctor);
    }

    public DoctorDTO updateDoctorProfile(Long doctorId, Doctor updatedDoctor) {
        Doctor existingDoctor = findById(doctorId);

        if (updatedDoctor.getSpecialization() != null) {
            existingDoctor.setSpecialization(updatedDoctor.getSpecialization());
        }
        if (updatedDoctor.getQualification() != null) {
            existingDoctor.setQualification(updatedDoctor.getQualification());
        }
        if (updatedDoctor.getLicenseNumber() != null) {
            existingDoctor.setLicenseNumber(updatedDoctor.getLicenseNumber());
        }
        if (updatedDoctor.getHospitalName() != null) {
            existingDoctor.setHospitalName(updatedDoctor.getHospitalName());
        }
        if (updatedDoctor.getYearsOfExperience() != null) {
            existingDoctor.setYearsOfExperience(updatedDoctor.getYearsOfExperience());
        }

        Doctor savedDoctor = doctorRepository.save(existingDoctor);
        return new DoctorDTO(savedDoctor);
    }
}