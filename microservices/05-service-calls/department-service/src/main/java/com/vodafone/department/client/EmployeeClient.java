package com.vodafone.department.client;

import com.vodafone.department.exception.ServiceUnavailableException;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpServerErrorException;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestClient;

import java.util.List;

/** The only class in this service that calls employee-service. */
@Component
public class EmployeeClient {

    private static final String SERVICE = "employee-service";    // the name in Consul, not an address

    private final RestClient restClient;

    public EmployeeClient(RestClient.Builder builder) {
        this.restClient = builder.baseUrl("http://" + SERVICE).build();
    }

    public List<Employee> findByDepartment(Long departmentId) {
        try {
            return restClient.get()
                    .uri("/api/employees?departmentId={id}", departmentId)
                    .retrieve()
                    .body(new ParameterizedTypeReference<List<Employee>>() { });
        } catch (ResourceAccessException | HttpServerErrorException | IllegalStateException e) {
            // connection refused, error in the other service, or no healthy instance in the registry
            throw new ServiceUnavailableException(SERVICE, e);
        }
    }
}
