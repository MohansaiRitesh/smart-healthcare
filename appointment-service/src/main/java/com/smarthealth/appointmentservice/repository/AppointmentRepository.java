package com.smarthealth.appointmentservice.repository;

import com.smarthealth.appointmentservice.model.Appointment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;

public interface AppointmentRepository extends JpaRepository<Appointment, Long> {

//    `@Query("SELECT a FROM Appointment a WHERE a.doctorName = :doctorName")
//    List<Appointment> findByDoctorName(@Param("doctorName") String doctorName);

    @Query("SELECT a FROM Appointment a WHERE a.hospitalName = :hospital AND a.status = :status")
    List<Appointment> findByHospitalAndStatus(@Param("hospital") String hospital,
                                              @Param("status") String status);

    List<Appointment> findByDoctorIdAndAppointmentDateBetween(Long doctorId, LocalDateTime start, LocalDateTime end);

    List<Appointment> findByDoctorId(Long doctorId);
}