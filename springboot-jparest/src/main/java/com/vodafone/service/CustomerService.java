package com.vodafone.service;

import com.vodafone.dto.OrderResponse;
import com.vodafone.entity.Customer;
import com.vodafone.entity.Order;
import com.vodafone.entity.OrderStatus;
import com.vodafone.exception.DuplicateEmailException;
import com.vodafone.exception.ResourceNotFoundException;
import com.vodafone.repository.CustomerRepository;
import com.vodafone.repository.OrderRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Service
@Transactional(readOnly = true)
public class CustomerService {

    private final CustomerRepository customerRepository;
    private final OrderRepository orderRepository;

    public CustomerService(CustomerRepository customerRepository, OrderRepository orderRepository) {
        this.customerRepository = customerRepository;
        this.orderRepository = orderRepository;
    }

    // ---------- customers ----------

    public List<Customer> getAllCustomers() {
        return customerRepository.findAll();
    }

    public Customer getCustomerById(Long id) {
        return customerRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Customer", id));
    }

    /** Creates a customer, plus any orders nested in the request (saved by cascade). */
    @Transactional
    public Customer createCustomer(Customer customer) {
        if (customerRepository.existsByEmailIgnoreCase(customer.getEmail())) {
            throw new DuplicateEmailException(customer.getEmail());
        }
        customer.setId(null);
        for (Order order : customer.getOrders()) {
            prepareNewOrder(order);
        }
        return customerRepository.save(customer);
    }

    /** Updates name and email only. Orders are managed through the /orders endpoints. */
    @Transactional
    public Customer updateCustomer(Long id, Customer customer) {
        Customer existing = getCustomerById(id);
        if (customerRepository.existsByEmailIgnoreCaseAndIdNot(customer.getEmail(), id)) {
            throw new DuplicateEmailException(customer.getEmail());
        }
        existing.setName(customer.getName());
        existing.setEmail(customer.getEmail());
        return existing;
    }

    /** Deletes the customer and, by cascade, all of their orders. */
    @Transactional
    public void deleteCustomer(Long id) {
        customerRepository.delete(getCustomerById(id));
    }

    // ---------- orders of one customer ----------

    public List<Order> getOrdersOfCustomer(Long customerId) {
        if (!customerRepository.existsById(customerId)) {
            throw new ResourceNotFoundException("Customer", customerId);
        }
        return orderRepository.findByCustomerIdOrderByOrderDateDescIdAsc(customerId);
    }

    @Transactional
    public Order addOrder(Long customerId, Order order) {
        Customer customer = getCustomerById(customerId);
        prepareNewOrder(order);
        customer.addOrder(order); // sets order.customer, keeping both sides in sync
        return orderRepository.save(order);
    }

    @Transactional
    public void removeOrder(Long customerId, Long orderId) {
        Customer customer = getCustomerById(customerId);
        Order order = orderRepository.findByIdAndCustomerId(orderId, customerId)
                .orElseThrow(() -> new ResourceNotFoundException("Order", orderId));
        customer.removeOrder(order); // orphanRemoval deletes the row
    }

    // ---------- all orders ----------

    public List<OrderResponse> getAllOrders() {
        return orderRepository.findAll().stream()
                .map(OrderResponse::from)
                .toList();
    }

    private void prepareNewOrder(Order order) {
        order.setId(null);
        if (order.getOrderDate() == null) {
            order.setOrderDate(LocalDate.now());
        }
        if (order.getStatus() == null) {
            order.setStatus(OrderStatus.PENDING);
        }
    }
}
