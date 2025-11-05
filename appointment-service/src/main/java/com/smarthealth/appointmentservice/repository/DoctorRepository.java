package com.smarthealth.appointmentservice.repository;

import com.smarthealth.appointmentservice.model.Doctor;
import org.springframework.data.jpa.repository.JpaRepository;

public interface DoctorRepository extends JpaRepository<Doctor, Long> {
}