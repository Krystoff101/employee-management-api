package com.krystoff.employeemanagement.service;

import com.krystoff.employeemanagement.dto.EmployeeRequest;
import com.krystoff.employeemanagement.dto.EmployeeResponse;
import com.krystoff.employeemanagement.model.Employee;
import com.krystoff.employeemanagement.repository.EmployeeRepository;
import org.springframework.stereotype.Service;

import java.util.List;


@Service
public class EmployeeService {

    private final EmployeeRepository employeeRepository;
    public EmployeeService(EmployeeRepository employeeRepository) {
        this.employeeRepository = employeeRepository;
    }
    public EmployeeResponse create(EmployeeRequest employeeRequest) {
        Employee employee = new Employee(
                employeeRequest.getName().trim(),
                employeeRequest.getEmail().trim(),
                employeeRequest.getDepartment().trim(),
                employeeRequest.getSalary(),
                employeeRequest.getHireDate()
        );
        Employee savedEmployee = employeeRepository.save(employee);
        return EmployeeResponse.from(savedEmployee);
    }

    public List<EmployeeResponse> findAll() {
        return employeeRepository.findAll().stream().map(EmployeeResponse::from).toList();
    }
}
