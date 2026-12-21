package com.vodafone.department.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import org.hibernate.annotations.DynamicUpdate;

import java.util.UUID;

/** This service knows nothing about employees: there is no employee list here. */
@Entity
@DynamicUpdate      // write only changed columns: renaming must not overwrite a status set meanwhile
@Table(name = "departments")
public class Department {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 50)
    private String name;

    @Column(length = 100)
    private String location;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private DepartmentStatus status = DepartmentStatus.ACTIVE;

    /** Identifies the running deletion, so an answer to an older one is not mistaken for it. */
    @Column(name = "deletion_id")
    private UUID deletionId;

    @Column(length = 200)
    private String note;

    public void startDeletion(UUID deletionId) {
        this.status = DepartmentStatus.DELETING;
        this.deletionId = deletionId;
        this.note = null;
    }

    public void cancelDeletion(String reason) {
        this.status = DepartmentStatus.ACTIVE;
        this.deletionId = null;
        this.note = reason;
    }

    public DepartmentStatus getStatus() { return status; }
    public UUID getDeletionId() { return deletionId; }
    public String getNote() { return note; }
    public Long getId() { return id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getLocation() { return location; }
    public void setLocation(String location) { this.location = location; }
}
