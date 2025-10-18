package com.whitelilly.sanjeevani.modules.user.service;

import com.whitelilly.sanjeevani.common.exceptions.BusinessException;
import com.whitelilly.sanjeevani.common.security.JwtService;
import com.whitelilly.sanjeevani.modules.health.model.entity.ChronicCondition;
import com.whitelilly.sanjeevani.modules.notification.service.EmailService;
import com.whitelilly.sanjeevani.modules.user.model.dto.LoginRequest;
import com.whitelilly.sanjeevani.modules.user.model.dto.LoginResponse;
import com.whitelilly.sanjeevani.modules.user.model.dto.RegisterRequest;
import com.whitelilly.sanjeevani.modules.user.model.entity.*;
import com.whitelilly.sanjeevani.modules.user.repository.PatientRepository;
import com.whitelilly.sanjeevani.modules.user.repository.DoctorRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@Slf4j
public class AuthService {
    private final UserService userService;
    private final PatientRepository patientRepository;
    private final DoctorRepository doctorRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final EmailService emailService; // Add this

    public AuthService(UserService userService, PatientRepository patientRepository,
                       DoctorRepository doctorRepository, PasswordEncoder passwordEncoder,
                       JwtService jwtService, EmailService emailService) { // Add EmailService
        this.userService = userService;
        this.patientRepository = patientRepository;
        this.doctorRepository = doctorRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
        this.emailService = emailService; // Initialize
    }

    @Transactional
    public LoginResponse register(RegisterRequest request) {
        // Check if user already exists
        if (userService.existsByEmail(request.getEmail())) {
            throw new BusinessException("User already exists with email: " + request.getEmail());
        }

        // Create user
        User user = new User();
        user.setEmail(request.getEmail());
        user.setPassword(passwordEncoder.encode(request.getPassword()));
        user.setName(request.getName());
        user.setPhoneNumber(request.getPhoneNumber());
        user.setRole(request.getRole() != null ? request.getRole() : User.UserRole.PATIENT);

        User savedUser = userService.save(user);

        // Create role-specific profile
        if (savedUser.getRole() == User.UserRole.PATIENT) {
            createPatientProfile(savedUser, request);
        } else if (savedUser.getRole() == User.UserRole.DOCTOR) {
            createDoctorProfile(savedUser, request);
        }

        // Send welcome email
        try {
            emailService.sendWelcomeEmail(savedUser.getEmail(), savedUser.getName());
            log.info("Welcome email sent to: {}", savedUser.getEmail());
        } catch (Exception e) {
            log.error("Failed to send welcome email to: {}", savedUser.getEmail(), e);
            // Don't throw exception - email failure shouldn't block registration
        }

        // Generate token
        String token = jwtService.generateToken(savedUser);
        return new LoginResponse(token, savedUser);
    }

    // ... rest of your existing methods remain the same ...
    private void createPatientProfile(User user, RegisterRequest request) {
        Patient patient = new Patient();
        patient.setUser(user);
        patient.setUuid(UUID.randomUUID().toString());
        patient.setBloodGroup(request.getBloodGroup());
        patient.setKnownAllergies(request.getKnownAllergies());
        patient.setEmergencyContactName(request.getEmergencyContactName());
        patient.setEmergencyContactPhone(request.getEmergencyContactPhone());
        patient.setAge(request.getAge());
        patient.setGender(request.getGender());

        // Handle ChronicCondition - set to NONE if null
        patient.setChronicCondition(request.getChronicCondition() != null ?
                request.getChronicCondition() : ChronicCondition.NONE);

        patient.setHeight(request.getHeight());
        patient.setWeight(request.getWeight());

        patientRepository.save(patient);
    }

    private void createDoctorProfile(User user, RegisterRequest request) {
        Doctor doctor = new Doctor();
        doctor.setUser(user);
        doctor.setSpecialization(request.getSpecialization());
        doctor.setQualification(request.getQualification());
        doctor.setLicenseNumber(request.getLicenseNumber());
        doctor.setHospitalName(request.getHospitalName());
        doctor.setYearsOfExperience(request.getYearsOfExperience());

        doctorRepository.save(doctor);
    }

    public LoginResponse login(LoginRequest request) {
        try {
            // Check if user exists
            if (!userService.existsByEmail(request.getEmail())) {
                throw new BusinessException("User not found with email: " + request.getEmail());
            }

            User user = userService.findByEmail(request.getEmail());

            if (!passwordEncoder.matches(request.getPassword(), user.getPassword())) {
                throw new BusinessException("Invalid password");
            }

            if (user.getStatus() != User.UserStatus.ACTIVE) {
                throw new BusinessException("Account is not active");
            }

            String token = jwtService.generateToken(user);
            return new LoginResponse(token, user);

        } catch (BusinessException e) {
            // Re-throw BusinessException as is
            throw e;
        } catch (Exception e) {
            // Catch any other exceptions and convert to BusinessException
            throw new BusinessException("Login failed: " + e.getMessage());
        }
    }
}