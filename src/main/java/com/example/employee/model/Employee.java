package com.example.employee.model;

import javax.persistence.*;
import java.time.*;

import com.example.employee.dto.EmployeeRequest;

@Entity
@Table(name = "employees")
public class Employee {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Version
    private Long version;
    @Column(name = "first_name", nullable = false, length = 60)
    private String firstName;
    @Column(name = "second_name", length = 60)
    private String secondName;
    @Column(name = "last_name", nullable = false, length = 60)
    private String lastName;
    @Column(name = "mother_last_name", length = 60)
    private String motherLastName;
    @Enumerated(EnumType.STRING)
    @Column(name = "gender", nullable = false, length = 20)
    private Gender gender;
    @Column(name = "birth_date", nullable = false)
    private LocalDate birthDate;
    @Column(name = "position", nullable = false, length = 80)
    private String position;
    @Column(name = "created_at",nullable = false, updatable = false)
    private Instant createdAt;
    @Column(name = "active", nullable = false)
    private Boolean active;

    protected Employee() {
    }

    public Employee(EmployeeRequest request) {
        apply(request);
    }

    @PrePersist
    void initialize() {
        createdAt = Instant.now();
    }

    public void apply(EmployeeRequest request) {
        this.firstName = request.firstName();
        this.secondName = request.secondName();
        this.lastName = request.lastName();
        this.motherLastName = request.maternalLastName();
        this.gender = request.gender();
        this.birthDate = request.birthDate();
        this.position = request.position();
        this.active = request.active();
    }

    public Long getId() {
        return id;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public String getFirstName() {
        return firstName;
    }

    public String getSecondName() {
        return secondName;
    }

    public String getLastName() {
        return lastName;
    }

    public String getMotherLastName() {
        return motherLastName;
    }

    public Gender getGender() {
        return gender;
    }

    public LocalDate getBirthDate() {
        return birthDate;
    }

    public String getPosition() {
        return position;
    }

    public Boolean getActive() {
        return active;
    }
}
