package com.example.employeeservice.client;

import com.example.employeeservice.dto.DepartmentResponse;
import com.example.employeeservice.exception.DepartmentNotFoundException;
import com.example.employeeservice.exception.DepartmentUnavailableException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.reactive.function.client.WebClientRequestException;
import org.springframework.web.reactive.function.client.WebClientResponseException;
import reactor.core.publisher.Mono;

import java.time.Duration;

@Component
public class DepartmentClient {
    private final WebClient webClient;

    public DepartmentClient(WebClient.Builder builder,
                            @Value("${department.service.url}") String serviceUrl) {
        this.webClient = builder.baseUrl(serviceUrl).build();
    }

    public DepartmentResponse getDepartment(Long departmentId) {
        try {
            DepartmentResponse result = webClient.get()
                    .uri("/api/departments/{id}", departmentId)
                    .retrieve()
                    .onStatus(status -> status.value() == 404,
                            response -> Mono.error(new DepartmentNotFoundException(
                                    "Department " + departmentId + " does not exist.")))
                    .bodyToMono(DepartmentResponse.class)
                    .block(Duration.ofSeconds(3));
            if (result == null) {
                throw new DepartmentUnavailableException("Department Service returned an empty response.", null);
            }
            return result;
        } catch (DepartmentNotFoundException ex) {
            throw ex;
        } catch (WebClientRequestException | WebClientResponseException ex) {
            throw new DepartmentUnavailableException("Department Service is unavailable. Try again later.", ex);
        }
    }
}
