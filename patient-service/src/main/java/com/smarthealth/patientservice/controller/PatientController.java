package com.smarthealth.patientservice.controller;

import com.smarthealth.patientservice.dto.AuthRequest;
import com.smarthealth.patientservice.dto.AuthResponse;
import com.smarthealth.patientservice.model.MedicalHistory;
import com.smarthealth.patientservice.model.Patient;
import com.smarthealth.patientservice.service.JwtService;
import com.smarthealth.patientservice.service.PatientService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@RestController
@RequestMapping("/patients")
@RequiredArgsConstructor
public class PatientController {

    private final PatientService patientService;
    private final JwtService jwtService;
    private final PasswordEncoder encoder;
    private static final Logger log = LoggerFactory.getLogger(PatientController.class);

    //Register new patient
    @PostMapping("/auth/register")
    public ResponseEntity<Patient> register(@RequestBody Patient patient) {
        return ResponseEntity.ok(patientService.register(patient));
    }

    //Authenticate and generate JWT
    @PostMapping("/auth/login")
    public ResponseEntity<?> login(@RequestBody AuthRequest request) {
        var patient = patientService.findByEmail(request.getEmail())
                .orElseThrow(() -> new RuntimeException("User not found"));
        if (encoder.matches(request.getPassword(), patient.getPassword())) {
            var token = jwtService.generateToken(patient.getEmail(), Map.of("role", "PATIENT"));
            return ResponseEntity.ok(new AuthResponse(token));
        }
        return ResponseEntity.status(401).body("Invalid credentials");
    }

    //Get all patients
    @GetMapping
    public ResponseEntity<List<Patient>> getAllPatients() {
        return ResponseEntity.ok(patientService.getAll());
    }

    @GetMapping("/patients/filter")
    public ResponseEntity<List<Patient>> filterPatients(
            @RequestParam int age,
            @RequestParam String city) {
        return ResponseEntity.ok(patientService.filterPatients(age, city));
    }

    //Uppercase transformation
    @GetMapping("/patients/names/uppercase")
    public ResponseEntity<List<String>> uppercaseNames() {
        return ResponseEntity.ok(patientService.getUppercaseNames());
    }

    @GetMapping("/stats/average-age-by-city")
    public ResponseEntity<Map<String, Double>> getAverageAgeByCity() {
        return ResponseEntity.ok(patientService.getAverageAgeByCity());
    }

    //Get a single patient's profile
    @GetMapping("/{id}")
    public ResponseEntity<Patient> getPatientById(@PathVariable Long id) {
        return ResponseEntity.ok(patientService.getPatientById(id));
    }

    //Update a patient's profile
    @PutMapping("/{id}")
    public ResponseEntity<Patient> updatePatient(@PathVariable Long id, @RequestBody Patient patientDetails) {
        return ResponseEntity.ok(patientService.updatePatient(id, patientDetails));
    }

    //Get a patient's medical history
    @GetMapping("/{patientId}/history")
    public ResponseEntity<List<MedicalHistory>> getMedicalHistory(@PathVariable Long patientId) {
        return ResponseEntity.ok(patientService.getMedicalHistory(patientId));
    }

    //Add a new medical history record
    @PostMapping("/{patientId}/history")
    public ResponseEntity<MedicalHistory> addMedicalHistory(@PathVariable Long patientId, @RequestBody MedicalHistory historyRecord) {
        return ResponseEntity.ok(patientService.addMedicalHistory(patientId, historyRecord));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<String> deletePatient(@PathVariable Long id) {

        log.info("ADMIN request (pre-authorized by gateway) to delete patient {}", id);
        patientService.deletePatient(id);
        return ResponseEntity.ok("Patient deleted successfully.");
    }
}