package com.krystoff.employeemanagement.integration;

import com.krystoff.employeemanagement.dto.EmployeeRequest;
import com.krystoff.employeemanagement.model.Employee;
import com.krystoff.employeemanagement.repository.EmployeeRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import tools.jackson.databind.ObjectMapper;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@WithMockUser(roles = "ADMIN")
public class EmployeeIntegrationTest {

    @Autowired
    private MockMvc mockMvc;
    @Autowired
    private EmployeeRepository employeeRepository;
    @Autowired
    private ObjectMapper objectMapper;

    @BeforeEach
    void setup(){
        employeeRepository.deleteAll();
    }
    @Test
    void ShouldGetAllEmployee() throws Exception {

        mockMvc.perform(get("/api/v1/employees"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$.length()").value(0));
    }

    @Test
    void shouldGetSavedEmployee() throws Exception {
        Employee employee = new Employee(
            "Jason Bourne",
                "JB@gmail.com",
                "IT",
                new BigDecimal("4000"),
                LocalDate.of(2025,12,12)
        );
        employeeRepository.save(employee);

        mockMvc.perform(get("/api/v1/employees"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].name").value("Jason Bourne"))
                .andExpect(jsonPath("$[0].email").value("JB@gmail.com"))
                .andExpect(jsonPath("$[0].department").value("IT"))
                .andExpect(jsonPath("$[0].salary").value((4000)))
                .andExpect(jsonPath("$[0].hireDate")
                        .value(("2025-12-12")));
    }
    @Test
    void shouldCreateEmployee() throws Exception{
        EmployeeRequest empRequest = new EmployeeRequest();
        empRequest.setName("Bossman");
        empRequest.setEmail("bossman@gmail.com");
        empRequest.setDepartment("IT");
        empRequest.setSalary(new BigDecimal("4000"));
        empRequest.setHireDate(LocalDate.of(2025,12,12));

        mockMvc.perform(post("/api/v1/employees")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(empRequest)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$").isMap())
                .andExpect(jsonPath("$.name").value("Bossman"))
                .andExpect(jsonPath("$.email").value("bossman@gmail.com"))
                .andExpect(jsonPath("$.department").value("IT"))
                .andExpect(jsonPath("$.salary").value(4000))
                .andExpect(jsonPath("$.hireDate").value("2025-12-12"));

        List<Employee> savedEmployees = employeeRepository.findAll();

        assertEquals(1,savedEmployees.size());
        assertEquals("Bossman",savedEmployees.get(0).getName());

    }

    @Test
    void shouldUpdateEmployee() throws Exception {
        Employee employee = new Employee(
                "Bossman",
                "bossman@gmail.com",
                "IT",
                new BigDecimal("4000"),
                LocalDate.of(2025,12,12)
        );
        Employee savedEmployee = employeeRepository.save(employee);
        Long id = savedEmployee.getId();

        EmployeeRequest empRequest = new EmployeeRequest();
        empRequest.setName("Bossmanamigos");
        empRequest.setEmail("bossman@gmail.com");
        empRequest.setDepartment("IT");
        empRequest.setSalary(new BigDecimal("3000"));
        empRequest.setHireDate(LocalDate.of(2025,12,12));

        mockMvc.perform(put("/api/v1/employees/"+id)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(empRequest)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(id))
                .andExpect(jsonPath("$.name").value("Bossmanamigos"))
                .andExpect(jsonPath("$.salary").value(3000));

        Employee updatedEmployee = employeeRepository.findById(id).orElseThrow();

        assertEquals("Bossmanamigos",updatedEmployee.getName());
        assertEquals(new BigDecimal("3000.00"),updatedEmployee.getSalary());

    }

    @Test
    void shouldDeleteEmployee() throws Exception {

        Employee employee = new Employee(
                "Jason Bourne",
                "JB@mail.com",
                "IT",
                new BigDecimal("4000"),
                LocalDate.of(2025,12,12)
        );
        Employee savedEmployee = employeeRepository.save(employee);
        Long id = savedEmployee.getId();

        mockMvc.perform(delete("/api/v1/employees/"+id))
                .andExpect(status().isNoContent());

        assertFalse(employeeRepository.existsById(id));
    }

    @Test
    void shouldReturnNotFoundWhenDeleteNonExistentEmployee() throws Exception {
            Long nonExistentEmployeeId = 1L;
        mockMvc.perform(delete("/api/v1/employees/" + nonExistentEmployeeId))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("Employee not found with id " + nonExistentEmployeeId));

        assertFalse(employeeRepository.existsById(nonExistentEmployeeId));
    }

    @Test
    void shouldRejectInvalidEmployee() throws Exception {

       EmployeeRequest empRequest = new EmployeeRequest();
       empRequest.setName("");
       empRequest.setEmail("invalid-email");
       empRequest.setDepartment("IT");
       empRequest.setSalary(new BigDecimal("4000"));
       empRequest.setHireDate(LocalDate.now().plusYears(1));

       mockMvc.perform(post("/api/v1/employees")
               .contentType(MediaType.APPLICATION_JSON)
               .content(objectMapper.writeValueAsString(empRequest)))
               .andExpect(status().isBadRequest())
               .andExpect(jsonPath("$.name").value("Name is required"))
               .andExpect(jsonPath("$.email").value("Email must be valid"))
               .andExpect(jsonPath("$.hireDate").value("Hire date cannot be in the future"));

       assertEquals(0,employeeRepository.count());

    }

    @Test
    void shouldReturnNotFoundWhenUpdatingNonexistentEmployee() throws Exception {

        Long nonExistentEmployeeId = 999L;
        EmployeeRequest empRequest = new EmployeeRequest();
        empRequest.setName("Bossman");
        empRequest.setEmail("bossman@gmail.com");
        empRequest.setDepartment("IT");
        empRequest.setSalary(new BigDecimal("4000"));
        empRequest.setHireDate(LocalDate.now());


        mockMvc.perform(put("/api/v1/employees/" + nonExistentEmployeeId)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(empRequest)))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message")
                        .value("Employee not found with id " + nonExistentEmployeeId));

        assertEquals(0,employeeRepository.count());
    }
    @Test
    void shouldReturnNotFoundWhenGettingNonexistentEmployee()throws Exception{
        Long nonExistentEmployeeId = 89234L;

        mockMvc.perform(get("/api/v1/employees/"+nonExistentEmployeeId))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("Employee not found with id " + nonExistentEmployeeId));
        assertEquals(0,employeeRepository.count());
    }



}
