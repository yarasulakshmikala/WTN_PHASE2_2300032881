package com.wipro.talentnext.courses.client;

import com.wipro.talentnext.courses.exception.DownstreamServiceUnavailableException;
import com.wipro.talentnext.courses.exception.RemoteStudentNotFoundException;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import io.github.resilience4j.retry.annotation.Retry;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

@Component
public class StudentServiceClient {
    private final RestClient restClient;

    public StudentServiceClient(RestClient.Builder builder) {
        this.restClient = builder.baseUrl("http://student-service").build();
    }

    @Retry(name = "studentLookup")
    @CircuitBreaker(name = "studentLookup", fallbackMethod = "lookupFallback")
    public StudentSummary findStudent(Long id) {
        return restClient.get().uri("/api/students/{id}", id).retrieve()
                .onStatus(status -> status.value() == 404,
                        (request, response) -> { throw new RemoteStudentNotFoundException(id); })
                .body(StudentSummary.class);
    }

    private StudentSummary lookupFallback(Long id, Throwable cause) {
        if (cause instanceof RemoteStudentNotFoundException notFound) {
            throw notFound;
        }
        throw new DownstreamServiceUnavailableException("Student Service is unavailable", cause);
    }
}
