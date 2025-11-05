package com.smarthealth.patientservice.service;

import com.smarthealth.patientservice.model.MedicalHistory;
import com.smarthealth.patientservice.model.Patient;
import com.smarthealth.patientservice.repository.MedicalHistoryRepository;
import com.smarthealth.patientservice.repository.PatientRepository;
import lombok.RequiredArgsConstructor;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.*;
import java.util.function.Predicate;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class PatientService {

    private final PatientRepository repository;
    private final PasswordEncoder encoder;
    private final MedicalHistoryRepository medicalHistoryRepository;

    //Get a logger instance for this class
    private static final Logger log = LoggerFactory.getLogger(PatientService.class);

    public Patient register(Patient patient) {
        patient.setPassword(encoder.encode(patient.getPassword()));
        return repository.save(patient);
    }

    public Optional<Patient> findByEmail(String email) {
        return repository.findByEmail(email);
    }

    public List<Patient> getAll() {
        return repository.findAll();
    }

    //filter patients by multiple conditions
    public List<Patient> filterPatients(int minAge, String city) {
        Predicate<Patient> olderThan = p -> p.getAge() > minAge;
        Predicate<Patient> fromCity = p -> p.getCity().equalsIgnoreCase(city);
        return repository.findAll()
                .stream()
                .filter(olderThan.and(fromCity))
                .collect(Collectors.toList());
    }

    //transform patient names to uppercase
    public List<String> getUppercaseNames() {
        return repository.findAll()
                .stream()
                .map(p -> p.getName().toUpperCase())
                .collect(Collectors.toList());
    }

    public Map<String, Double> getAverageAgeByCity() {
        return repository.findAll()
                .stream()
                .collect(Collectors.groupingBy(
                        Patient::getCity,
                        Collectors.averagingInt(Patient::getAge)
                ));
    }

    //Get a single patient by ID
    public Patient getPatientById(Long id) {
        log.info("Fetching patient by ID: {}", id);
        return repository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Patient not found with ID: " + id));
    }

    //Update a patient's profile
    public Patient updatePatient(Long id, Patient patientDetails) {
        log.info("Updating patient with ID: {}", id);
        Patient existingPatient = getPatientById(id);

        // Update fields - never update ID, email, or password this way
        existingPatient.setName(patientDetails.getName());
        existingPatient.setAge(patientDetails.getAge());
        existingPatient.setCity(patientDetails.getCity());
        existingPatient.setBloodGroup(patientDetails.getBloodGroup());

        return repository.save(existingPatient);
    }

    //Get medical history for a patient
    public List<MedicalHistory> getMedicalHistory(Long patientId) {
        log.info("Fetching medical history for patient ID: {}", patientId);
        return medicalHistoryRepository.findByPatientId(patientId);
    }

    //Add a new medical history record
    public MedicalHistory addMedicalHistory(Long patientId, MedicalHistory historyRecord) {
        log.info("Attempting to add medical history for patient ID: {}", patientId);
        try {
            Patient patient = getPatientById(patientId);
            historyRecord.setPatient(patient);
            MedicalHistory savedHistory = medicalHistoryRepository.save(historyRecord);
            log.info("Successfully added new medical history record with ID {} for patient ID {}", savedHistory.getId(), patientId);
            return savedHistory;
        } catch (Exception e) {
            log.error("Failed to add medical history for patient ID {}: {}", patientId, e.getMessage());
            throw e; // Re-throw the exception after logging
        }
    }

    public void deletePatient(Long id) {
        log.info("Attempting to delete patient with ID: {}", id);
        if (!repository.existsById(id)) {
            log.warn("Failed to delete. Patient not found with ID: {}", id);
            throw new EntityNotFoundException("Patient not found with ID: " + id);
        }
        repository.deleteById(id);
        log.info("Successfully deleted patient with ID: {}", id);
    }
}