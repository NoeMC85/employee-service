package com.example.employee.dto;

import java.time.*;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.example.employee.model.Gender;

public record EmployeeResponse(Long id, String firstName, String secondName, String lastName, String maternalLastName,
                               int age, Gender gender, @JsonFormat(pattern = "dd-MM-yyyy") LocalDate birthDate,
                               String position, Instant createdAt, boolean active) {
}
