package com.vadafone.spingboot_security.config;

import com.vadafone.spingboot_security.entity.AppUser;
import com.vadafone.spingboot_security.entity.Employee;
import com.vadafone.spingboot_security.entity.Role;
import com.vadafone.spingboot_security.repository.AppUserRepository;
import com.vadafone.spingboot_security.repository.EmployeeRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.core.annotation.Order;
import org.springframework.core.io.ClassPathResource;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import tools.jackson.core.type.TypeReference;
import tools.jackson.databind.json.JsonMapper;

import java.io.IOException;
import java.io.InputStream;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

/**
 * Loads mock users and employees from src/main/resources/mock-data/*.json at start-up.
 * Idempotent: a user is skipped if its username exists, an employee if its email exists,
 * so it is safe to run on every start. Disable with app.mock-data.enabled=false.
 */
@Component
@Order(2) // after AdminSeeder
@ConditionalOnProperty(name = "app.mock-data.enabled", havingValue = "true", matchIfMissing = true)
public class MockDataSeeder implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(MockDataSeeder.class);

    /** Shape of an entry in users.json (plain-text password, hashed before saving). */
    record MockUser(String username, String password, String fullName, String email, String phone, Role role) {
    }

    /** Shape of an entry in employees.json. */
    record MockEmployee(String firstName, String lastName, String email, String department,
                        String designation, BigDecimal salary, LocalDate joiningDate) {
    }

    private final AppUserRepository userRepository;
    private final EmployeeRepository employeeRepository;
    private final PasswordEncoder passwordEncoder;
    private final JsonMapper jsonMapper;

    public MockDataSeeder(AppUserRepository userRepository, EmployeeRepository employeeRepository,
                          PasswordEncoder passwordEncoder, JsonMapper jsonMapper) {
        this.userRepository = userRepository;
        this.employeeRepository = employeeRepository;
        this.passwordEncoder = passwordEncoder;
        this.jsonMapper = jsonMapper;
    }

    @Override
    @Transactional
    public void run(String... args) throws IOException {
        int users = 0;
        for (MockUser m : read("mock-data/users.json", new TypeReference<List<MockUser>>() { })) {
            if (userRepository.existsByUsername(m.username())
                    || (m.email() != null && userRepository.existsByEmail(m.email()))) {
                continue;
            }
            AppUser u = new AppUser(m.username(), passwordEncoder.encode(m.password()),
                    m.fullName(), m.email(), m.role());
            u.setPhone(m.phone());
            userRepository.save(u);
            users++;
        }

        int employees = 0;
        for (MockEmployee m : read("mock-data/employees.json", new TypeReference<List<MockEmployee>>() { })) {
            if (employeeRepository.existsByEmail(m.email())) {
                continue;
            }
            Employee e = new Employee();
            e.setFirstName(m.firstName());
            e.setLastName(m.lastName());
            e.setEmail(m.email());
            e.setDepartment(m.department());
            e.setDesignation(m.designation());
            e.setSalary(m.salary());
            e.setJoiningDate(m.joiningDate());
            employeeRepository.save(e);
            employees++;
        }

        log.info("Mock data loaded: {} new user(s), {} new employee(s)", users, employees);
    }

    private <T> List<T> read(String path, TypeReference<List<T>> type) throws IOException {
        try (InputStream in = new ClassPathResource(path).getInputStream()) {
            return jsonMapper.readValue(in, type);
        }
    }
}
