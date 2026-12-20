package com.krystoff.employeemanagement.service;

import com.krystoff.employeemanagement.dto.EmployeeRequest;
import com.krystoff.employeemanagement.dto.EmployeeResponse;
import com.krystoff.employeemanagement.exception.EmployeeNotFoundException;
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

    public EmployeeResponse update(Long id, EmployeeRequest employeeRequest) {
        Employee employee = employeeRepository.findById(id).orElseThrow(()-> new EmployeeNotFoundException("Employee not found with id " + id));
        employee.setName(employeeRequest.getName().trim());
        employee.setEmail(employeeRequest.getEmail().trim());
        employee.setDepartment(employeeRequest.getDepartment().trim());
        employee.setSalary(employeeRequest.getSalary());
        employee.setHireDate(employeeRequest.getHireDate());
        Employee updated = employeeRepository.save(employee);
        return EmployeeResponse.from(updated);
    }

    public void delete(Long id) {
        if(!employeeRepository.existsById(id)){
            throw new EmployeeNotFoundException("Employee not found with id " + id);
        }
        employeeRepository.deleteById(id);
    }

    public EmployeeResponse findById(Long id) {
        Employee employee = employeeRepository.findById(id).orElseThrow(()-> new EmployeeNotFoundException("Employee not found with id " + id));
            return EmployeeResponse.from(employee);
        }
}



