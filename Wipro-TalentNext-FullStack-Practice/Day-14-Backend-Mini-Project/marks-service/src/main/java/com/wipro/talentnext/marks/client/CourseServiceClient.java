package com.wipro.talentnext.marks.client;

import com.wipro.talentnext.marks.exception.DownstreamServiceUnavailableException;
import com.wipro.talentnext.marks.exception.RemoteResourceNotFoundException;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import io.github.resilience4j.retry.annotation.Retry;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

@Component
public class CourseServiceClient {
    private final RestClient restClient;
    public CourseServiceClient(RestClient.Builder builder) { this.restClient = builder.baseUrl("http://course-service").build(); }

    @Retry(name = "courseLookup")
    @CircuitBreaker(name = "courseLookup", fallbackMethod = "fallback")
    public CourseSummary findCourse(Long id) {
        return restClient.get().uri("/api/courses/{id}", id).retrieve()
                .onStatus(status -> status.value() == 404,
                        (request, response) -> { throw new RemoteResourceNotFoundException("Course " + id + " does not exist"); })
                .body(CourseSummary.class);
    }

    private CourseSummary fallback(Long id, Throwable cause) {
        if (cause instanceof RemoteResourceNotFoundException notFound) throw notFound;
        throw new DownstreamServiceUnavailableException("Course Service is unavailable", cause);
    }
}
