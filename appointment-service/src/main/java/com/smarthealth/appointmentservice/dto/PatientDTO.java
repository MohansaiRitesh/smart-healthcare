package com.smarthealth.appointmentservice.dto;

import lombok.Data;

@Data
public class PatientDTO {
    private Long id;
    private String name;
    private String email;
    private String city;
    private String bloodGroup;
}