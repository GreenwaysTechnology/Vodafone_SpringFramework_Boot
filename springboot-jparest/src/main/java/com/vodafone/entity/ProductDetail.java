package com.vodafone.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * One-to-one with {@link Product}. This is the OWNING side: the product_details
 * table holds the foreign key column product_id (unique, so each product has at most one detail).
 */
@Entity
@Table(name = "product_details")
public class ProductDetail {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Size(max = 500, message = "Description must not exceed 500 characters")
    @Column(length = 500)
    private String description;

    @NotBlank(message = "Manufacturer is required")
    @Size(max = 100, message = "Manufacturer must not exceed 100 characters")
    @Column(nullable = false, length = 100)
    private String manufacturer;

    @Min(value = 0, message = "Warranty months must not be negative")
    @Max(value = 120, message = "Warranty months must not exceed 120")
    @Column(name = "warranty_months")
    private Integer warrantyMonths;

    @JsonIgnore // the product already contains this detail in JSON; avoids infinite recursion
    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "product_id", nullable = false, unique = true)
    private Product product;

    public ProductDetail() {
    }

    public ProductDetail(String description, String manufacturer, Integer warrantyMonths) {
        this.description = description;
        this.manufacturer = manufacturer;
        this.warrantyMonths = warrantyMonths;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getManufacturer() {
        return manufacturer;
    }

    public void setManufacturer(String manufacturer) {
        this.manufacturer = manufacturer;
    }

    public Integer getWarrantyMonths() {
        return warrantyMonths;
    }

    public void setWarrantyMonths(Integer warrantyMonths) {
        this.warrantyMonths = warrantyMonths;
    }

    public Product getProduct() {
        return product;
    }

    public void setProduct(Product product) {
        this.product = product;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof ProductDetail other)) return false;
        return id != null && id.equals(other.id);
    }

    @Override
    public int hashCode() {
        return getClass().hashCode();
    }

    @Override
    public String toString() {
        // product is left out to avoid infinite recursion with Product.toString()
        return "ProductDetail{id=" + id + ", description='" + description + "', manufacturer='"
                + manufacturer + "', warrantyMonths=" + warrantyMonths + '}';
    }
}
