package com.krystoff.employeemanagement.service;

import com.krystoff.employeemanagement.dto.EmployeeRequest;
import com.krystoff.employeemanagement.dto.EmployeeResponse;
import com.krystoff.employeemanagement.exception.EmployeeNotFoundException;
import com.krystoff.employeemanagement.model.Employee;
import com.krystoff.employeemanagement.repository.EmployeeRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;


@ExtendWith(MockitoExtension.class)
public class EmployeeServiceTest {
    @Mock
    private EmployeeRepository repo;
    @InjectMocks
    private EmployeeService service;

    @Test
     @DisplayName("Passed:Find Employee by Id")
    void testfindbyid() {
        //arrange
        Employee employee = new Employee(
                "Bossman",
                "BMan@gmail.com",
                "IT",
                new BigDecimal("4000"),
                LocalDate.of(2026, 12, 12)
        );
        Long  id = 1L;
        employee.setId(id);

       when(repo.findById(id)).thenReturn(Optional.of(employee));

        EmployeeResponse actualResponse = service.findById(id);
        assertEquals("Bossman",actualResponse.getName());
        assertEquals(id,actualResponse.getId());
        verify(repo,times(1)).findById(id);
    }

    @Test
    void testFindByIdNotFound() {

        Long id = 999L;
        when(repo.findById(id)).thenReturn(Optional.empty());

        assertThrows(EmployeeNotFoundException.class, () -> service.findById(id));
    //    EmployeeNotFoundException e = assertThrows(EmployeeNotFoundException.class,()-> service.findById(id));
     //   assertEquals("Employee not found with id " + id, e.getMessage());
        verify(repo,times(1)).findById(id);

    }
    @Test
    void testCreateEmployee() {

        EmployeeRequest employeeRequest = new EmployeeRequest();
                employeeRequest.setName(" Jesus Christ ");
                employeeRequest.setEmail(" JC@heaven.com ");
                employeeRequest.setDepartment(" Throne ");
                employeeRequest.setSalary(BigDecimal.valueOf(1000));
                employeeRequest.setHireDate(LocalDate.of(2026, 12, 12));

                when(repo.save(any(Employee.class)))
                        .thenAnswer(invocation -> invocation.getArgument(0));

                EmployeeResponse response = service.create(employeeRequest);
                assertNotNull(response);
                assertEquals("Jesus Christ",response.getName());
                assertEquals("JC@heaven.com",response.getEmail());
                assertEquals("Throne",response.getDepartment());
                assertEquals(BigDecimal.valueOf(1000),response.getSalary());
                assertEquals(LocalDate.of(2026, 12, 12),response.getHireDate());
        ArgumentCaptor<Employee> captor = ArgumentCaptor.forClass(Employee.class);
                verify(repo).save(captor.capture());
                Employee capturedEmployee = captor.getValue();
        assertEquals("Jesus Christ",capturedEmployee.getName());


    }

    @Test
    void testFindAllEmployees() {
            Employee emp1 = new Employee(
                "Bossman",
                "BMsuper@gmail.com",
                "IT",
                new BigDecimal("4000"),
                LocalDate.of(2026, 12, 12)
            );
            Employee emp2 = new Employee(
                    "Jesus Christ",
                    "JC@heaven.com",
                    "Throne",
                    new BigDecimal("5000"),
                    LocalDate.of(2026, 12, 12)
            );

            List<Employee>employeeList =  List.of(emp1, emp2);
            when(repo.findAll()).thenReturn(employeeList);

            List<EmployeeResponse> actualResponse = service.findAll();

            assertEquals(2,actualResponse.size());

            assertEquals("Bossman",actualResponse.get(0).getName());
            assertEquals("Jesus Christ",actualResponse.get(1).getName());


            verify(repo,times(1)).findAll();
    }
    @Test
    void TestDeleteEmployeeById() {

            Long id = 1L;
            when(repo.existsById(id)).thenReturn(true);

            service.delete(id);

            verify(repo,times(1)).deleteById(id);

    }
    @Test
    void testDeleteEmployeeByIdNotFound() {
        Long id = 999L;
        when(repo.existsById(id)).thenReturn(false);

        EmployeeNotFoundException e = assertThrows(EmployeeNotFoundException.class, ()
        -> service.delete(id));
        assertEquals("Employee not found with id " + id, e.getMessage());
        verify(repo, never()).deleteById(id);

    }
    @Test
    void testUpdateEmployee() {


        Employee existingEmployee = new Employee(
                "Ann Barette",
                "ABbarette@gmail.com",
                "Production",
                new BigDecimal("4000"),
                LocalDate.of(2026, 12, 12)
        );
        Long id = 1L;
        existingEmployee.setId(id);
        EmployeeRequest employeeRequest = new EmployeeRequest();
                employeeRequest.setName(" Annie Barette ");
                employeeRequest.setEmail(" ABbarette@gmail.com ");
                employeeRequest.setDepartment("IT");
                employeeRequest.setSalary(BigDecimal.valueOf(2000));
                employeeRequest.setHireDate(LocalDate.of(2026, 12, 12));

                when(repo.findById(id)).thenReturn(Optional.of(existingEmployee));
                when(repo.save(any(Employee.class))).thenAnswer(invocation -> invocation.getArgument(0));

                EmployeeResponse actualResponse = service.update(id, employeeRequest);
                assertEquals("Annie Barette",actualResponse.getName());
                assertEquals("ABbarette@gmail.com",actualResponse.getEmail());
                assertEquals("IT",actualResponse.getDepartment());
                assertEquals(BigDecimal.valueOf(2000),actualResponse.getSalary());
                assertEquals(LocalDate.of(2026, 12, 12),actualResponse.getHireDate());
                verify(repo,times(1)).findById(id);
                verify(repo,times(1)).save(any(Employee.class));
    }

    @Test
    void testUpdateEmployeeNotFound() {
        Long id = 999L;
        EmployeeRequest  employeeRequest = new EmployeeRequest();
        when(repo.findById(id)).thenReturn(Optional.empty());
        EmployeeNotFoundException e = assertThrows(EmployeeNotFoundException.class, ()
        -> service.update(id, employeeRequest));
        assertEquals("Employee not found with id " + id, e.getMessage());
        verify(repo,never()).save(any(Employee.class));
    }

}
