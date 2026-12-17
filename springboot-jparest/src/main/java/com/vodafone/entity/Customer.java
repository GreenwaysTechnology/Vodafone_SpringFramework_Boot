package com.vodafone.entity;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OrderBy;
import jakarta.persistence.Table;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import java.util.ArrayList;
import java.util.List;

/**
 * The "one" side of Customer 1 --- * Order.
 * This is the INVERSE side (mappedBy): the foreign key column customer_id lives in the orders table.
 */
@Entity
@Table(name = "customers")
public class Customer {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "Name is required")
    @Size(min = 2, max = 100, message = "Name must be between 2 and 100 characters")
    @Column(nullable = false, length = 100)
    private String name;

    @NotBlank(message = "Email is required")
    @Email(message = "Email must be a valid email address")
    @Size(max = 150, message = "Email must not exceed 150 characters")
    @Column(nullable = false, unique = true, length = 150)
    private String email;

    // cascade = ALL: saving/deleting a customer saves/deletes its orders.
    // orphanRemoval: an order removed from this list is deleted from the database.
    @Valid
    @OneToMany(mappedBy = "customer", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("orderDate DESC, id ASC")
    private List<Order> orders = new ArrayList<>();

    public Customer() {
    }

    public Customer(String name, String email) {
        this.name = name;
        this.email = email;
    }

    /** Adds an order and sets its customer, keeping both sides of the relationship in sync. */
    public void addOrder(Order order) {
        orders.add(order);
        order.setCustomer(this);
    }

    /** Removes an order and clears its customer; orphanRemoval then deletes the row. */
    public void removeOrder(Order order) {
        orders.remove(order);
        order.setCustomer(null);
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public List<Order> getOrders() {
        return orders;
    }

    /**
     * Used by JSON deserialization. Keeps the same list instance (Hibernate requires that for
     * orphanRemoval) and links every order back to this customer.
     */
    public void setOrders(List<Order> orders) {
        this.orders.clear();
        if (orders != null) {
            orders.forEach(this::addOrder);
        }
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Customer other)) return false;
        return id != null && id.equals(other.id);
    }

    @Override
    public int hashCode() {
        return getClass().hashCode();
    }

    @Override
    public String toString() {
        // orders are left out to avoid loading them and infinite recursion with Order.toString()
        return "Customer{id=" + id + ", name='" + name + "', email='" + email + "'}";
    }
}
