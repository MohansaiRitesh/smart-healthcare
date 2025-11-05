package com.smarthealth.appointmentservice.controller;

import com.smarthealth.appointmentservice.dto.PatientDTO;
import com.smarthealth.appointmentservice.model.Appointment;
import com.smarthealth.appointmentservice.service.AppointmentService;
import com.smarthealth.appointmentservice.service.PatientClient;
import com.smarthealth.appointmentservice.service.PatientWebClient;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Flux;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/appointments")
@RequiredArgsConstructor
public class AppointmentController {

    private final AppointmentService appointmentService;
    private final PatientClient patientClient;
    private final PatientWebClient patientWebClient;

    //Create new appointment
    @PostMapping
    public ResponseEntity<Appointment> create(@RequestBody Appointment appointment) {
        return ResponseEntity.ok(appointmentService.createAppointment(appointment));
    }

    //Get all appointments
    @GetMapping
    public ResponseEntity<List<Appointment>> getAll() {
        return ResponseEntity.ok(appointmentService.getAllAppointments());
    }

    //Get appointments by doctor
    @GetMapping("/doctor/{doctorId}")
    public ResponseEntity<List<Appointment>> getByDoctor(@PathVariable Long doctorId) {
        return ResponseEntity.ok(appointmentService.getByDoctorId(doctorId));
    }

    //Interservice call
    @GetMapping("/patients")
    public ResponseEntity<List<PatientDTO>> getAllPatientsFromPatientService() {
        return ResponseEntity.ok(patientClient.getAllPatients());
    }

    @GetMapping("/hospitals/distinct")
    public ResponseEntity<List<String>> distinctHospitals() {
        return ResponseEntity.ok(appointmentService.getDistinctHospitals());
    }

    //WebClient
    @GetMapping("/v2/patients")
    public ResponseEntity<Flux<PatientDTO>> getAllPatientsUsingWebClient() {
        return ResponseEntity.ok(patientWebClient.getAllPatientsReactive());
    }

    @GetMapping("/stats/patients-by-doctor")
    public ResponseEntity<Map<Long, List<Long>>> getPatientIdsByDoctor() {
        return ResponseEntity.ok(appointmentService.getPatientIdsByDoctor());
    }
}