package com.krystoff.employeemanagement.controller;

import com.krystoff.employeemanagement.dto.EmployeeRequest;
import com.krystoff.employeemanagement.dto.EmployeeResponse;
import com.krystoff.employeemanagement.service.EmployeeService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/employees")
public class EmployeeController {

    public EmployeeService  employeeService;
    public EmployeeController(EmployeeService employeeService)
    {
        this.employeeService = employeeService;
    }

    @PostMapping
    public ResponseEntity<EmployeeResponse>createEmployee(@Valid @RequestBody EmployeeRequest employeeRequest){
        EmployeeResponse created = employeeService.create(employeeRequest);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    @GetMapping
    public ResponseEntity<List<EmployeeResponse>> getAllEmployees(){
        return ResponseEntity.ok(employeeService.findAll());
    }
}
