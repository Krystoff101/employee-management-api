package com.krystoff.employeemanagement.dto;

import com.krystoff.employeemanagement.model.Employee;

import java.math.BigDecimal;
import java.time.LocalDate;

public class EmployeeResponse {

    private final Long id;
    private final String name;
    private final String email;
    private final String department;
    private final BigDecimal salary;
    private final LocalDate hireDate;

    public EmployeeResponse(Long id, String name, String email, String department, BigDecimal salary, LocalDate hireDate) {
        this.id = id;
        this.name = name;
        this.email = email;
        this.department = department;
        this.salary = salary;
        this.hireDate = hireDate;
    }

    public static  EmployeeResponse from(Employee employee) {
        return  new EmployeeResponse(
                employee.getId(),
                employee.getName(),
                employee.getEmail(),
                employee.getDepartment(),
                employee.getSalary(),
                employee.getHireDate()
        );
    }

    public Long getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getEmail() {
        return email;
    }

    public String getDepartment() {
        return department;
    }

    public BigDecimal getSalary() {
        return salary;
    }

    public LocalDate getHireDate() {
        return hireDate;
    }
}
