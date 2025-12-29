package com.example.Employee_Payroll.controller;


import com.example.Employee_Payroll.dto.request.EmployeeCreateRequestDto;
import com.example.Employee_Payroll.dto.response.BonusCalculationDto;
import com.example.Employee_Payroll.dto.response.EmployeeResponseDto;
import com.example.Employee_Payroll.dto.response.SalaryBreakDownDto;
import com.example.Employee_Payroll.exceptions.EmployeeNotFoundException;
import com.example.Employee_Payroll.exceptions.GlobalExceptionHandler;
import com.example.Employee_Payroll.exceptions.IllegalArgumentException;
import com.example.Employee_Payroll.service.EmployeeService;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.util.Arrays;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * Controller tests for EmployeeController with 100% coverage.
 */
@ExtendWith(MockitoExtension.class)
class EmployeeControllerTest {

    @Mock
    private EmployeeService employeeService;

    @InjectMocks
    private EmployeeController employeeController;

    private MockMvc mockMvc;

    @BeforeEach
    void setup() {
        mockMvc = MockMvcBuilders
                .standaloneSetup(employeeController)
                .setControllerAdvice(new GlobalExceptionHandler())
                .build();
    }

    // ----------------------------------------------------------------------
    // POST /api/employee
    // ----------------------------------------------------------------------
    @Test
    @DisplayName("createEmployee: success -> returns 201 with response body")
    void createEmployee_success() throws Exception {
        EmployeeResponseDto response = buildEmployeeResponse(1L, "Alice", "IT", 50000.0, 3);
        when(employeeService.createEmployee(any(EmployeeCreateRequestDto.class))).thenReturn(response);

        String requestJson = """
            {
              "name": "Alice",
              "department": "IT",
              "basicSalary": 50000.0,
              "expYrs": 3
            }
            """;

        mockMvc.perform(post("/api/employee")
                .contentType(MediaType.APPLICATION_JSON)
                .content(requestJson))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.name").value("Alice"))
                .andExpect(jsonPath("$.department").value("IT"))
                .andExpect(jsonPath("$.basicSalary").value(50000.0))
                .andExpect(jsonPath("$.expYrs").value(3));

        verify(employeeService, times(1)).createEmployee(any(EmployeeCreateRequestDto.class));
    }

//    @Test
//    @DisplayName("createEmployee: service throws custom IllegalArgumentException -> 400 with message")
//    void createEmployee_serviceThrowsIllegalArgument_400() throws Exception {
//        when(employeeService.createEmployee(any(EmployeeCreateRequestDto.class)))
//                .thenThrow(new IllegalArgumentException("Invalid name"));
//
//        String requestJson = """
//            {
//              "name": "",
//              "department": "IT",
//              "basicSalary": 50000.0,
//              "expYrs": 3
//            }
//            """;
//
//        mockMvc.perform(post("/api/employee")
//                .contentType(MediaType.APPLICATION_JSON)
//                .content(requestJson))
//                .andExpect(status().isBadRequest())
//                .andExpect(jsonPath("$.message").value("Invalid name"));
//
//        verify(employeeService, times(1)).createEmployee(any(EmployeeCreateRequestDto.class));
//    }

    /**
     * This test assumes EmployeeCreateRequestDto has validation annotations like @NotBlank, @Positive, etc.
     * If not, comment this test out until you add them.
     */
    @Test
    @DisplayName("createEmployee: invalid payload -> @Valid triggers MethodArgumentNotValidException -> 400")
    void createEmployee_invalidPayload_beanValidation_400() throws Exception {
        String invalidRequestJson = "{}"; // missing all fields

        mockMvc.perform(post("/api/employee")
                .contentType(MediaType.APPLICATION_JSON)
                .content(invalidRequestJson))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").exists());

        verify(employeeService, never()).createEmployee(any(EmployeeCreateRequestDto.class));
    }

    // ----------------------------------------------------------------------
    // GET /api/employee/{id}
    // ----------------------------------------------------------------------
    @Test
    @DisplayName("getEmployeeById: success -> returns 200")
    void getEmployeeById_success() throws Exception {
        EmployeeResponseDto response = buildEmployeeResponse(2L, "Bob", "HR", 40000.0, 1);
        when(employeeService.getEmployeeById(2L)).thenReturn(response);

        mockMvc.perform(get("/api/employee/{id}", 2L))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(2))
                .andExpect(jsonPath("$.name").value("Bob"))
                .andExpect(jsonPath("$.department").value("HR"))
                .andExpect(jsonPath("$.basicSalary").value(40000.0))
                .andExpect(jsonPath("$.expYrs").value(1));

        verify(employeeService, times(1)).getEmployeeById(2L);
    }

    @Test
    @DisplayName("getEmployeeById: not found -> 404 with message")
    void getEmployeeById_notFound_404() throws Exception {
        when(employeeService.getEmployeeById(99L))
                .thenThrow(new EmployeeNotFoundException("Employee With Given Id :99 Not Found "));

        mockMvc.perform(get("/api/employee/{id}", 99L))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("Employee With Given Id :99 Not Found "));

        verify(employeeService, times(1)).getEmployeeById(99L);
    }

    // ----------------------------------------------------------------------
    // GET /api/employee
    // ----------------------------------------------------------------------
    @Test
    @DisplayName("getAllEmployees: success -> returns 200 with list")
    void getAllEmployees_success() throws Exception {
        List<EmployeeResponseDto> list = Arrays.asList(
                buildEmployeeResponse(1L, "A", "IT", 30000.0, 0),
                buildEmployeeResponse(2L, "B", "HR", 35000.0, 1)
        );
        when(employeeService.getAllEmployees()).thenReturn(list);

        mockMvc.perform(get("/api/employee"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].name").value("A"))
                .andExpect(jsonPath("$[1].department").value("HR"));

        verify(employeeService, times(1)).getAllEmployees();
    }

    // ----------------------------------------------------------------------
    // DELETE /api/employee/{id}
    // ----------------------------------------------------------------------
    @Test
    @DisplayName("deleteEmployee: success -> returns 204")
    void deleteEmployee_success() throws Exception {
        doNothing().when(employeeService).deleteEmployee(10L);

        mockMvc.perform(delete("/api/employee/{id}", 10L))
                .andExpect(status().isNoContent());

        verify(employeeService, times(1)).deleteEmployee(10L);
    }

    @Test
    @DisplayName("deleteEmployee: not found -> 404")
    void deleteEmployee_notFound_404() throws Exception {
        doThrow(new EmployeeNotFoundException("Employee With Given Id :7 Not Found "))
                .when(employeeService).deleteEmployee(7L);

        mockMvc.perform(delete("/api/employee/{id}", 7L))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("Employee With Given Id :7 Not Found "));

        verify(employeeService, times(1)).deleteEmployee(7L);
    }

    // ----------------------------------------------------------------------
    // PUT /api/employee/{id}
    // ----------------------------------------------------------------------
    @Test
    @DisplayName("updateEmployee: success -> 200 with response")
    void updateEmployee_success() throws Exception {
        EmployeeResponseDto response = buildEmployeeResponse(5L, "Charlie", "Ops", 55000.0, 4);
        when(employeeService.updateEmployee(eq(5L), any(EmployeeCreateRequestDto.class))).thenReturn(response);

        String requestJson = """
            {
              "name": "Charlie",
              "department": "Ops",
              "basicSalary": 55000.0,
              "expYrs": 4
            }
            """;

        mockMvc.perform(put("/api/employee/{id}", 5L)
                .contentType(MediaType.APPLICATION_JSON)
                .content(requestJson))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(5))
                .andExpect(jsonPath("$.name").value("Charlie"))
                .andExpect(jsonPath("$.department").value("Ops"))
                .andExpect(jsonPath("$.basicSalary").value(55000.0))
                .andExpect(jsonPath("$.expYrs").value(4));

        verify(employeeService, times(1)).updateEmployee(eq(5L), any(EmployeeCreateRequestDto.class));
    }

    @Test
    @DisplayName("updateEmployee: service throws IllegalArgumentException -> 400")
    void updateEmployee_serviceThrowsIllegalArgument_400() throws Exception {
        when(employeeService.updateEmployee(eq(6L), any(EmployeeCreateRequestDto.class)))
                .thenThrow(new IllegalArgumentException("Invalid Department Name"));

        String requestJson = """
            {
              "name": "X",
              "department": "",
              "basicSalary": 5000.0,
              "expYrs": 1
            }
            """;

        mockMvc.perform(put("/api/employee/{id}", 6L)
                .contentType(MediaType.APPLICATION_JSON)
                .content(requestJson))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Invalid Department Name"));

        verify(employeeService, times(1)).updateEmployee(eq(6L), any(EmployeeCreateRequestDto.class));
    }

    @Test
    @DisplayName("updateEmployee: not found -> 404")
    void updateEmployee_notFound_404() throws Exception {
        when(employeeService.updateEmployee(eq(66L), any(EmployeeCreateRequestDto.class)))
                .thenThrow(new EmployeeNotFoundException("Employee With Given Id :66 Not Found "));

        String requestJson = """
            {
              "name": "Y",
              "department": "IT",
              "basicSalary": 6000.0,
              "expYrs": 2
            }
            """;

        mockMvc.perform(put("/api/employee/{id}", 66L)
                .contentType(MediaType.APPLICATION_JSON)
                .content(requestJson))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("Employee With Given Id :66 Not Found "));

        verify(employeeService, times(1)).updateEmployee(eq(66L), any(EmployeeCreateRequestDto.class));
    }

    // ----------------------------------------------------------------------
    // GET /api/employee/{id}/salary-breakdown
    // ----------------------------------------------------------------------
    @Test
    @DisplayName("getSalaryBreakDownById: success -> 200 with computed fields")
    void getSalaryBreakDown_success() throws Exception {
        SalaryBreakDownDto dto = new SalaryBreakDownDto(9L, 1000.0, 200.0, 1200.0, 0.0);
        when(employeeService.getSalaryBreaKDown(9L)).thenReturn(dto);

        mockMvc.perform(get("/api/employee/{id}/salary-breakdown", 9L))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.employeeId").value(9))
                .andExpect(jsonPath("$.basicSalary").value(1000.0))
                .andExpect(jsonPath("$.hra").value(200.0))
                .andExpect(jsonPath("$.pf").value(1200.0))
                .andExpect(jsonPath("$.grossSalary").value(0.0));

        verify(employeeService, times(1)).getSalaryBreaKDown(9L);
    }

    @Test
    @DisplayName("getSalaryBreakDownById: not found -> 404")
    void getSalaryBreakDown_notFound_404() throws Exception {
        when(employeeService.getSalaryBreaKDown(404L))
                .thenThrow(new EmployeeNotFoundException("Employee With Given Id :404 Not Found "));

        mockMvc.perform(get("/api/employee/{id}/salary-breakdown", 404L))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("Employee With Given Id :404 Not Found "));

        verify(employeeService, times(1)).getSalaryBreaKDown(404L);
    }

    // ----------------------------------------------------------------------
    // GET /api/employee/{id}/bonus
    // ----------------------------------------------------------------------
    @Test
    @DisplayName("getBonusDetailsById: success -> 200 with fields")
    void getBonusDetails_success() throws Exception {
        BonusCalculationDto dto = new BonusCalculationDto(12L, 5, 150.0, 1150.0);
        when(employeeService.getBonusDetailsByID(12L)).thenReturn(dto);

        mockMvc.perform(get("/api/employee/{id}/bonus", 12L))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.employeeId").value(12))
                .andExpect(jsonPath("$.expYrs").value(5))
                .andExpect(jsonPath("$.bonusAmount").value(150.0))
                .andExpect(jsonPath("$.finalSalaryAfterBonus").value(1150.0));

        verify(employeeService, times(1)).getBonusDetailsByID(12L);
    }

    @Test
    @DisplayName("getBonusDetailsById: not found -> 404")
    void getBonusDetails_notFound_404() throws Exception {
        when(employeeService.getBonusDetailsByID(13L))
                .thenThrow(new EmployeeNotFoundException("Employee With Given Id :13 Not Found "));

        mockMvc.perform(get("/api/employee/{id}/bonus", 13L))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("Employee With Given Id :13 Not Found "));

        verify(employeeService, times(1)).getBonusDetailsByID(13L);
    }

    // ----------------------------------------------------------------------
    // Helpers
    // ----------------------------------------------------------------------
    private EmployeeResponseDto buildEmployeeResponse(Long id, String name, String dept, Double basic, Integer exp) {
        EmployeeResponseDto dto = new EmployeeResponseDto();
        dto.setId(id);
        dto.setName(name);
        dto.setDepartment(dept);
        dto.setBasicSalary(basic);
        dto.setExpYrs(exp);
        return dto;
    }
}
