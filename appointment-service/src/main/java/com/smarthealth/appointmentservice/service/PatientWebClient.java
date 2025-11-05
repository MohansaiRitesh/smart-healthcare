package com.smarthealth.appointmentservice.service;

import com.smarthealth.appointmentservice.dto.PatientDTO;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Flux;

@Service
public class PatientWebClient {

    private final WebClient webClient;

    // The WebClient.Builder bean is used to build the final WebClient instance
    public PatientWebClient(WebClient.Builder webClientBuilder) {
        // We build the client and set the base URL to the patient-service
        this.webClient = webClientBuilder.baseUrl("http://patient-service").build();
    }

    public Flux<PatientDTO> getAllPatientsReactive() {
        return this.webClient
                .get() // HTTP GET
                .uri("/patients") // The endpoint on the patient-service
                .retrieve() // Execute the request
                .bodyToFlux(PatientDTO.class); // Convert the response body to a stream of PatientDTOs
    }
}