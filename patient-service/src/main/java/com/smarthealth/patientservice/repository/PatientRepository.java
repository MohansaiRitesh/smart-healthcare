package com.smarthealth.patientservice.repository;

import com.smarthealth.patientservice.model.Patient;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface PatientRepository extends JpaRepository<Patient, Long> {

    Optional<Patient> findByEmail(String email);

    //find patients older than given age
    @Query("SELECT p FROM Patient p WHERE p.age > :age")
    List<Patient> findPatientsOlderThan(@Param("age") int age);

    //search by city and blood group
    @Query("SELECT p FROM Patient p WHERE p.city = :city AND p.bloodGroup = :bloodGroup")
    List<Patient> findByCityAndBloodGroup(@Param("city") String city,
                                          @Param("bloodGroup") String bloodGroup);
}