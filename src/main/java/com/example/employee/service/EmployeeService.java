package com.example.employee.service;

import com.example.employee.dto.*;
import com.example.employee.model.Employee;
import com.example.employee.repository.EmployeeRepository;
import com.example.employee.error.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.data.domain.Sort;
import org.springframework.data.domain.PageRequest;

import java.time.*;
import java.util.*;
import javax.validation.Validator;

import com.fasterxml.jackson.databind.*;
import com.fasterxml.jackson.core.JsonProcessingException;

@Service
@Transactional(readOnly = true)
public class EmployeeService {
    private static final int MAX_BATCH = 100;
    private final EmployeeRepository repository;
    private final Validator validator;
    private final ObjectMapper mapper;

    public EmployeeService(EmployeeRepository repository, Validator validator, ObjectMapper mapper) {
        this.repository = repository;
        this.validator = validator;
        this.mapper = mapper;
    }

    private Employee find(Long id) {
        return repository.findById(id).orElseThrow(() -> new EmployeeNotFoundException(id));
    }

    private EmployeeResponse response(Employee e) {
        return new EmployeeResponse(e.getId(), e.getFirstName(), e.getSecondName(), e.getLastName(), e.getMotherLastName(), Period.between(e.getBirthDate(), LocalDate.now(ZoneOffset.UTC)).getYears(), e.getGender(), e.getBirthDate(), e.getPosition(), e.getCreatedAt(), e.getActive());
    }

    private EmployeeRequest decode(JsonNode node) {
        if (node == null || !node.isObject()) throw new InvalidRequestException("Expected an employee object");
        try {
            EmployeeRequest request = mapper.treeToValue(node, EmployeeRequest.class);
            var errors = validator.validate(request);
            if (!errors.isEmpty())
                throw new InvalidRequestException(errors.stream().map(v -> v.getPropertyPath() + ": " + v.getMessage()).sorted().reduce((a, b) -> a + "; " + b).orElse("Invalid employee"));
            return request;
        } catch (JsonProcessingException ex) {
            throw new InvalidRequestException("Invalid employee fields or date format");
        }
    }

    public List<EmployeeResponse> list(Integer page, Integer size) {
        if (page == null && size == null)
            return repository.findAll(Sort.by("id")).stream().map(this::response).toList();
        int p = page == null ? 0 : page, s = size == null ? 20 : size;
        if (p < 0 || s < 1 || s > 100) throw new InvalidRequestException("Invalid pagination");
        return repository.findAll(PageRequest.of(p, s, Sort.by("id"))).stream().map(this::response).toList();
    }

    public EmployeeResponse get(Long id) {
        return response(find(id));
    }

    @Transactional
    public List<EmployeeResponse> create(JsonNode body) {
        List<Employee> employees = new ArrayList<>();
        if (body.isArray()) {
            if (body.size() == 0 || body.size() > MAX_BATCH)
                throw new InvalidRequestException("Batch must contain 1 to 100 employees");
            body.forEach(n -> employees.add(new Employee(decode(n))));
        } else employees.add(new Employee(decode(body)));
        return repository.saveAllAndFlush(employees).stream().map(this::response).toList();
    }

    @Transactional
    public EmployeeResponse update(Long id, JsonNode body) {
        Employee e = find(id);
        if (!body.isObject() || body.isEmpty()) throw new InvalidRequestException("Expected non-empty update object");
        var merged = mapper.valueToTree(new EmployeeRequest(e.getFirstName(), e.getSecondName(), e.getLastName(), e.getMotherLastName(), e.getGender(), e.getBirthDate(), e.getPosition(), e.getActive()));
        body.fields().forEachRemaining(entry -> ((com.fasterxml.jackson.databind.node.ObjectNode) merged).set(entry.getKey(), entry.getValue()));
        e.apply(decode(merged));
        return response(repository.saveAndFlush(e));
    }

    @Transactional
    public void delete(Long id) {
        repository.delete(find(id));
        repository.flush();
    }

    public List<EmployeeResponse> search(String name) {
        if (name == null || name.isBlank() || name.length() > 80)
            throw new InvalidRequestException("Invalid search name");
        return repository.findByFirstNameContainingIgnoreCaseOrSecondNameContainingIgnoreCaseOrderByIdAsc(name.trim(), name.trim()).stream().map(this::response).toList();
    }
}
