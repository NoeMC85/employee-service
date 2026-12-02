package com.example.employee.dto;

import java.time.LocalDate;
import javax.validation.constraints.*;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.example.employee.model.Gender;

public record EmployeeRequest(@NotBlank @Size(max = 80) String firstName,
                              @Size(max = 80) String secondName,
                              @NotBlank @Size(max = 80) String lastName,
                              @Size(max = 80) String maternalLastName,
                              @NotNull Gender gender,
                              @NotNull @Past @JsonFormat(pattern = "dd-MM-yyyy") LocalDate birthDate,
                              @NotBlank @Size(max = 120) String position,
                              @NotNull Boolean active) {
}
