package com.vodafone.employee.client;

import com.vodafone.employee.exception.ServiceUnavailableException;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.HttpServerErrorException;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestClient;

import java.util.Optional;

/** The only class in this service that calls department-service. */
@Component
public class DepartmentClient {

    private static final String SERVICE = "department-service";    // the name in Consul, not an address

    private final RestClient restClient;

    public DepartmentClient(RestClient.Builder builder) {
        this.restClient = builder.baseUrl("http://" + SERVICE).build();
    }

    /** Empty when the department does not exist: a 404 is an answer, not a failure. */
    public Optional<Department> findById(Long id) {
        try {
            return Optional.ofNullable(restClient.get()
                    .uri("/api/departments/{id}", id)
                    .retrieve()
                    .body(Department.class));
        } catch (HttpClientErrorException.NotFound e) {
            return Optional.empty();
        } catch (ResourceAccessException | HttpServerErrorException | IllegalStateException e) {
            // connection refused, error in the other service, or no healthy instance in the registry
            throw new ServiceUnavailableException(SERVICE, e);
        }
    }
}
