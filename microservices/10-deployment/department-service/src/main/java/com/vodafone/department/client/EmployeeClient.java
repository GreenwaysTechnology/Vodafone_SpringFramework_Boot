package com.vodafone.department.client;

import com.vodafone.department.exception.ServiceUnavailableException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.cloud.client.circuitbreaker.CircuitBreaker;
import org.springframework.cloud.client.circuitbreaker.CircuitBreakerFactory;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.core.retry.RetryPolicy;
import org.springframework.core.retry.RetryTemplate;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpServerErrorException;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestClient;

import java.time.Duration;
import java.util.List;

/**
 * The only class in this service that calls employee-service. Three layers protect each call,
 * from the inside to the outside:
 * <pre>
 * timeout          give up waiting for one attempt               consul-config/department-service.yaml
 * retry            try once more, on the next instance           here
 * circuit breaker  after many failures, stop calling for a while consul-config/application.yaml
 * </pre>
 */
@Component
public class EmployeeClient {

    private static final Logger log = LoggerFactory.getLogger(EmployeeClient.class);
    private static final String SERVICE = "employee-service";    // the name in Consul, not an address

    private final RestClient restClient;
    private final CircuitBreaker circuitBreaker;

    /** Safe here because a GET changes nothing. A repeated POST could create something twice. */
    private final RetryTemplate retry = new RetryTemplate(RetryPolicy.builder()
            .includes(ResourceAccessException.class, HttpServerErrorException.class)
            .maxRetries(1)
            .delay(Duration.ofMillis(100))
            .build());

    public EmployeeClient(RestClient.Builder builder, CircuitBreakerFactory<?, ?> circuitBreakers) {
        this.restClient = builder.baseUrl("http://" + SERVICE).build();
        this.circuitBreaker = circuitBreakers.create(SERVICE);
    }

    /** @throws ServiceUnavailableException when all attempts failed, or the circuit is open */
    public List<Employee> findByDepartment(Long departmentId) {
        return circuitBreaker.run(() -> retry.invoke(() -> call(departmentId)), failure -> {
            log.warn("No answer from {}: {}", SERVICE, failure.toString());
            throw new ServiceUnavailableException(SERVICE, failure);
        });
    }

    /** One attempt. */
    private List<Employee> call(Long departmentId) {
        return restClient.get()
                .uri("/api/employees?departmentId={id}", departmentId)
                .retrieve()
                .body(new ParameterizedTypeReference<List<Employee>>() { });
    }
}
