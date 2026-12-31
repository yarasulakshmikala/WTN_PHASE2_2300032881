package com.wipro.talentnext.marks.client;

import com.wipro.talentnext.marks.exception.DownstreamServiceUnavailableException;
import com.wipro.talentnext.marks.exception.RemoteResourceNotFoundException;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import io.github.resilience4j.retry.annotation.Retry;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

@Component
public class StudentServiceClient {
    private final RestClient restClient;
    public StudentServiceClient(RestClient.Builder builder) { this.restClient = builder.baseUrl("http://student-service").build(); }

    @Retry(name = "studentLookup")
    @CircuitBreaker(name = "studentLookup", fallbackMethod = "fallback")
    public StudentSummary findStudent(Long id) {
        return restClient.get().uri("/api/students/{id}", id).retrieve()
                .onStatus(status -> status.value() == 404,
                        (request, response) -> { throw new RemoteResourceNotFoundException("Student " + id + " does not exist"); })
                .body(StudentSummary.class);
    }

    private StudentSummary fallback(Long id, Throwable cause) {
        if (cause instanceof RemoteResourceNotFoundException notFound) throw notFound;
        throw new DownstreamServiceUnavailableException("Student Service is unavailable", cause);
    }
}
