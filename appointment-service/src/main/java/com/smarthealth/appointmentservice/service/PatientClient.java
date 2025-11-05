package com.smarthealth.appointmentservice.service;

import com.smarthealth.appointmentservice.dto.PatientDTO;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.Arrays;
import java.util.List;

@Service
@RequiredArgsConstructor
public class PatientClient {

    private final RestTemplate restTemplate;

    @Value("${patient.service.url}")
    private String patientServiceUrl;

    public List<PatientDTO> getAllPatients() {
        PatientDTO[] response = restTemplate.getForObject(patientServiceUrl, PatientDTO[].class);
        return Arrays.asList(response);
    }

    public PatientDTO getPatientById(Long id) {
        return restTemplate.getForObject(patientServiceUrl + "/" + id, PatientDTO.class);
    }
}