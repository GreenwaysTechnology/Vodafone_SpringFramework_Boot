package com.vodafone.employee.client;

import com.vodafone.employee.exception.ServiceUnavailableException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.cloud.client.circuitbreaker.CircuitBreaker;
import org.springframework.cloud.client.circuitbreaker.CircuitBreakerFactory;
import org.springframework.core.retry.RetryPolicy;
import org.springframework.core.retry.RetryTemplate;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.HttpServerErrorException;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestClient;

import java.time.Duration;
import java.util.Optional;

/**
 * The only class in this service that calls department-service. Three layers protect each call,
 * from the inside to the outside:
 * <pre>
 * timeout          give up waiting for one attempt               consul-config/employee-service.yaml
 * retry            try once more, on the next instance           here
 * circuit breaker  after many failures, stop calling for a while consul-config/application.yaml
 * </pre>
 */
@Component
public class DepartmentClient {

    private static final Logger log = LoggerFactory.getLogger(DepartmentClient.class);
    private static final String SERVICE = "department-service";    // the name in Consul, not an address

    private final RestClient restClient;
    private final CircuitBreaker circuitBreaker;

    /** Safe here because a GET changes nothing. A repeated POST could create something twice. */
    private final RetryTemplate retry = new RetryTemplate(RetryPolicy.builder()
            .includes(ResourceAccessException.class, HttpServerErrorException.class)
            .maxRetries(1)
            .delay(Duration.ofMillis(100))
            .build());

    public DepartmentClient(RestClient.Builder builder, CircuitBreakerFactory<?, ?> circuitBreakers) {
        this.restClient = builder.baseUrl("http://" + SERVICE).build();
        this.circuitBreaker = circuitBreakers.create(SERVICE);
    }

    /**
     * Empty when the department does not exist.
     *
     * @throws ServiceUnavailableException when nobody can tell: all attempts failed, or the circuit is open
     */
    public Optional<Department> findById(Long id) {
        return circuitBreaker.run(() -> retry.invoke(() -> call(id)), failure -> {
            log.warn("No answer from {}: {}", SERVICE, failure.toString());
            throw new ServiceUnavailableException(SERVICE, failure);
        });
    }

    /** One attempt. A 404 is an answer, not a failure: it is not retried and does not open the circuit. */
    private Optional<Department> call(Long id) {
        try {
            return Optional.ofNullable(restClient.get()
                    .uri("/api/departments/{id}", id)
                    .retrieve()
                    .body(Department.class));
        } catch (HttpClientErrorException.NotFound e) {
            return Optional.empty();
        }
    }
}
