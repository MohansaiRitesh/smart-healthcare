package com.smarthealth.appointmentservice.service;

import com.smarthealth.appointmentservice.model.Appointment;
import com.smarthealth.appointmentservice.repository.AppointmentRepository;
import com.smarthealth.appointmentservice.repository.DoctorRepository;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Service
@RequiredArgsConstructor
public class AppointmentService {

    private final AppointmentRepository repository;
    private final DoctorRepository doctorRepository;

    private static final Logger log = LoggerFactory.getLogger(AppointmentService.class);

    public Appointment createAppointment(Appointment appointment) {
        log.info("Attempting to book appointment for patient {} with doctor {}", appointment.getPatientId(), appointment.getDoctorId());

        //Verify the doctor exists
        doctorRepository.findById(appointment.getDoctorId())
                .orElseThrow(() -> new EntityNotFoundException("Doctor not found with ID: " + appointment.getDoctorId()));

        //CONFLICT PREVENTION LOGIC
        LocalDateTime requestedTime = appointment.getAppointmentDate();
        LocalDateTime windowStart = requestedTime.minusMinutes(29); // Check for a 1-hour window
        LocalDateTime windowEnd = requestedTime.plusMinutes(29);

        List<Appointment> conflictingAppointments = repository.findByDoctorIdAndAppointmentDateBetween(
                appointment.getDoctorId(), windowStart, windowEnd);

        if (!conflictingAppointments.isEmpty()) {
            throw new IllegalStateException("Booking conflict: Doctor already has an appointment at the requested time.");
        }

        //Set status and save if no conflict is found
        appointment.setStatus("SCHEDULED");
        return repository.save(appointment);
    }

    public List<Appointment> getAllAppointments() {
        return repository.findAll();
    }

    // Functional programming: group appointments by hospital
    public List<String> getDistinctHospitals() {
        return repository.findAll()
                .stream()
                .map(Appointment::getHospitalName)
                .distinct()
                .collect(Collectors.toList());
    }

    public Map<Long, List<Long>> getPatientIdsByDoctor() {
        return repository.findAll()
                .stream()
                .collect(Collectors.groupingBy(
                        Appointment::getDoctorId,
                        Collectors.mapping(
                                Appointment::getPatientId,
                                Collectors.toList()
                        )
                ));
    }

    public List<Appointment> getByDoctorId(Long doctorId) {
        log.info("Fetching all appointments for doctor ID: {}", doctorId);
        return repository.findByDoctorId(doctorId);
    }
}