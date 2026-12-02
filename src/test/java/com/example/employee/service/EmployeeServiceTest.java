package com.example.employee.service;

import com.example.employee.repository.EmployeeRepository;
import com.example.employee.error.*;
import com.example.employee.model.Employee;
import com.fasterxml.jackson.databind.*;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;

import javax.validation.Validation;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class EmployeeServiceTest {
    @Mock
    EmployeeRepository repository;
    ObjectMapper mapper;
    EmployeeService service;

    @BeforeEach
    void setup() {
        mapper = new ObjectMapper().registerModule(new JavaTimeModule());
        service = new EmployeeService(repository, Validation.buildDefaultValidatorFactory().getValidator(), mapper);
    }

    JsonNode valid() throws Exception {
        return mapper.readTree("{\"firstName\":\"John\",\"lastName\":\"Smith\",\"gender\":\"MALE\",\"birthDate\":\"15-05-1990\",\"position\":\"Developer\",\"active\":true}");
    }

    @Test
    void missingEmployee() {
        when(repository.findById(1L)).thenReturn(Optional.empty());
        assertThrows(EmployeeNotFoundException.class, () -> service.get(1L));
    }

    @Test
    void invalidBatchIsNotPersisted() throws Exception {
        var batch = mapper.createArrayNode().add(valid()).add(mapper.createObjectNode());
        assertThrows(InvalidRequestException.class, () -> service.create(batch));
        verifyNoInteractions(repository);
    }

    @Test
    void createsEmployee() throws Exception {
        when(repository.saveAllAndFlush(anyList())).thenAnswer(i -> i.getArgument(0));
        assertEquals("John", service.create(valid()).get(0).firstName());
    }

    @Test
    void partialUpdatePreservesFields() throws Exception {
        var employee = new Employee(mapper.treeToValue(valid(), com.example.employee.dto.EmployeeRequest.class));
        when(repository.findById(1L)).thenReturn(Optional.of(employee));
        when(repository.saveAndFlush(employee)).thenReturn(employee);
        var result = service.update(1L, mapper.readTree("{\"active\":false}"));
        assertFalse(result.active());
        assertEquals("John", result.firstName());
    }

    @Test
    void rejectsBlankSearch() {
        assertThrows(InvalidRequestException.class, () -> service.search(" "));
        verifyNoInteractions(repository);
    }

    @Test
    void deletesExistingEmployee() throws Exception {
        var employee = new Employee(mapper.treeToValue(valid(), com.example.employee.dto.EmployeeRequest.class));
        when(repository.findById(1L)).thenReturn(Optional.of(employee));
        service.delete(1L);
        verify(repository).delete(employee);
    }
}
