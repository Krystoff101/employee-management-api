package com.krystoff.employeemanagement.controller;


import com.krystoff.employeemanagement.config.SecurityConfig;
import com.krystoff.employeemanagement.dto.EmployeeRequest;
import com.krystoff.employeemanagement.dto.EmployeeResponse;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

import com.krystoff.employeemanagement.exception.EmployeeNotFoundException;
import com.krystoff.employeemanagement.security.CustomUserDetailsService;
import com.krystoff.employeemanagement.service.EmployeeService;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import tools.jackson.databind.ObjectMapper;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(EmployeeController.class)
@Import(SecurityConfig.class)
@ActiveProfiles("test")
@WithMockUser(roles = "ADMIN")
public class EmployeeControllerTest {

    @Autowired
    private MockMvc mockMvc;
    @Autowired
    private ObjectMapper objectMapper;
    @MockitoBean
    private EmployeeService service;

    @MockitoBean
    private CustomUserDetailsService customUserDetailsService;


    @Test
    @Tag("delete")
    @WithMockUser(roles = "USER")
    void shouldRejectDeleteEmployeeForUser()throws Exception{

        mockMvc.perform(delete("/api/v1/employees/1"))
                .andExpect(status().isForbidden());

        verify(service, never()).delete(anyLong());

    }

    @Test
    @Tag("get")
    void shouldGetEmployeeById() throws Exception {

        EmployeeResponse employeeResponse = new EmployeeResponse(
                1L,
                "Bossman",
                "bossman@gmail.com",
                "IT",
                new BigDecimal("4000"),
                LocalDate.of(2026,12,12)
        );
        when(service.findById(1L)).thenReturn(employeeResponse);

        mockMvc.perform(get("/api/v1/employees/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Bossman"))
                 .andExpect(jsonPath("$.email").value("bossman@gmail.com"))
                .andExpect(jsonPath("$.department").value("IT"))
                .andExpect(jsonPath("$.salary").value(4000))
                 .andExpect(jsonPath("$.hireDate").value("2026-12-12"));
    }
    @Test
    @Tag("get")
    void  shouldGetEmployeeByIdNotFound() throws Exception {
        when(service.findById(999L)).thenThrow(new EmployeeNotFoundException("Employee not found with id 999"));

        mockMvc.perform(get("/api/v1/employees/999"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("Employee not found with id 999"));
    }

    @Test
    @Tag("get")
    void shouldGetAllEmployees()  throws Exception {
        EmployeeResponse empResponse1 = new EmployeeResponse(
                1L,
                "Bossman",
                "bossman@gmail.com",
                "IT",
                new BigDecimal("4000"),
                LocalDate.of(2026,12,12)
        );
        EmployeeResponse empResponse2 = new EmployeeResponse(
                2L,
                "Jesus Christ",
                "JC@heaven.com",
                "Throne",
                new BigDecimal("5000"),
                LocalDate.of(2026, 12, 12)
        );
        List<EmployeeResponse> employeeResponseList = List.of(empResponse1, empResponse2);
        when(service.findAll()).thenReturn(employeeResponseList);
        mockMvc.perform(get("/api/v1/employees"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].id").value(1))
                .andExpect(jsonPath("$[1].id").value(2))
                .andExpect(jsonPath("$[0].name").value("Bossman"))
                .andExpect(jsonPath("$[1].name").value("Jesus Christ"));
    }
    @Test
    @Tag("post")
    void shouldCreateEmployee() throws Exception {

        EmployeeRequest employeeRequest = new EmployeeRequest();
        employeeRequest.setName("Mitchelle");
        employeeRequest.setEmail("Mitchelle@gmail.com");
        employeeRequest.setDepartment("IT");
        employeeRequest.setSalary(new BigDecimal("4000"));
        employeeRequest.setHireDate(LocalDate.of(2024, 12, 12));

        EmployeeResponse empResponse = new EmployeeResponse(
                1L,
                "Mitchelle",
                "Mitchelle@gmail.com",
                "IT",
                new BigDecimal(4000),
                LocalDate.of(2024,12,12)
        );
        when(service.create(any(EmployeeRequest.class))).thenReturn(empResponse);

        mockMvc.perform(post("/api/v1/employees")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(employeeRequest)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.name").value("Mitchelle"))
                .andExpect(jsonPath("$.email").value("Mitchelle@gmail.com"))
                .andExpect(jsonPath("$.department").value("IT"))
                .andExpect(jsonPath("$.salary").value(4000))
                .andExpect(jsonPath("$.hireDate").value("2024-12-12"));

    }
    @Test
    @Tag("post")
    void shouldReturnBadRequestWhenCreateEmployee() throws Exception {
        EmployeeRequest empRequest = new EmployeeRequest();
        empRequest.setName("");
        empRequest.setEmail("");
        empRequest.setDepartment("IT");
        empRequest.setSalary(new BigDecimal("4000"));
        empRequest.setHireDate(LocalDate.of(2027, 12, 12));

        mockMvc.perform(post("/api/v1/employees")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(empRequest)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.name").value("Name is required"))
                .andExpect(jsonPath("$.email").value("Email is required"))
                .andExpect(jsonPath("$.hireDate").value("Hire date cannot be in the future"));
        verify(service, never()).create(any(EmployeeRequest.class));
    }

    @Test
    @Tag("put")
    void shouldUpdateEmployee() throws Exception {

        EmployeeRequest empRequest = new EmployeeRequest();
        empRequest.setName("Mitchelle");
        empRequest.setEmail("Mitchelle@gmail.com");
        empRequest.setDepartment("IT");
        empRequest.setSalary(new BigDecimal(4000));
        empRequest.setHireDate(LocalDate.of(2024, 12, 12));

        EmployeeResponse empResponseFromUpdate = new EmployeeResponse(
                1L,
                "Mitchelle",
                "Mitchelle@gmail.com",
                "IT",
                new BigDecimal(4000),
                LocalDate.of(2024,12,12)
        );

        when(service.update(eq(1L), any(EmployeeRequest.class))).thenReturn(empResponseFromUpdate);

        mockMvc.perform(put("/api/v1/employees/1")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(empRequest)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.name").value("Mitchelle"))
                .andExpect(jsonPath("$.email").value("Mitchelle@gmail.com"))
                .andExpect(jsonPath("$.department").value("IT"))
                .andExpect(jsonPath("$.salary").value(4000))
                .andExpect(jsonPath("$.hireDate").value("2024-12-12"));
    }
    @Test
    @Tag("put")
    void shouldReturnNotFoundWhenUpdateEmployeeDoesNotExist() throws Exception {

        EmployeeRequest empRequest = new EmployeeRequest();
        empRequest.setName("Mitchelle");
        empRequest.setEmail("Mitchelle@gmail.com");
        empRequest.setDepartment("IT");
        empRequest.setSalary(new BigDecimal("4000"));
        empRequest.setHireDate(LocalDate.of(2024, 12, 12));

        when(service.update(eq(239L), any(EmployeeRequest.class)))
                .thenThrow(new EmployeeNotFoundException("Employee not found with id 239"));

        mockMvc.perform(put("/api/v1/employees/239")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(empRequest)))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("Employee not found with id 239"));
    }
    @Test
    @Tag("delete")
    void shouldDeleteEmployee() throws Exception {
        doNothing().when(service).delete(eq(1L));
        mockMvc.perform(delete("/api/v1/employees/1"))
                .andExpect(status().isNoContent());
                verify(service,times(1)).delete(1L);
    }

    @Test
    @Tag("delete")
    void shouldReturnNotFoundWhenDeleteEmployeeDoesNotExist() throws Exception {
        doThrow(new EmployeeNotFoundException("Employee not found with id 999"))
                .when(service).delete(eq(999L));

        mockMvc.perform(delete("/api/v1/employees/999"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("Employee not found with id 999"));
    }


}
