
package com.revature.project1.repository.entity;

import jakarta.persistence.*;
import java.time.OffsetDateTime;

@Entity
@Table(name = "applications")
public class Application {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "application_id")
    private Long applicationId;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @Column(name = "status", nullable = false, length = 10)
    private String status = "PENDING";

    @ManyToOne(fetch = FetchType.LAZY, optional = true)
    @JoinColumn(name = "employee_id", nullable = true)
    private User employee;

    @Column(name = "application_timestamp", nullable = false)
    private OffsetDateTime timeStamp;

    // Constructors

    public Application() {
    }

    public Application(User user) {
        this.user = user;
        this.status = "PENDING";
    }

    public Application(User user, String status, User employee) {
        this.user = user;
        this.status = status;
        this.employee = employee;
    }

    // Lifecycle callback

    @PrePersist
    public void prePersist() {
        if (timeStamp == null) {
            timeStamp = OffsetDateTime.now();
        }
    }

    // Getters and Setters

    public Long getApplicationId() {
        return applicationId;
    }

    public void setApplicationId(Long applicationId) {
        this.applicationId = applicationId;
    }

    public User getUser() {
        return user;
    }

    public void setUser(User user) {
        this.user = user;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public User getEmployee() {
        return employee;
    }

    public void setEmployee(User employee) {
        this.employee = employee;
    }

    public OffsetDateTime getTimeStamp() {
        return timeStamp;
    }

    public void setTimeStamp(OffsetDateTime timeStamp) {
        this.timeStamp = timeStamp;
    }
}
