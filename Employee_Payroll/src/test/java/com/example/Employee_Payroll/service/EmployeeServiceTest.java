
package com.example.Employee_Payroll.service;

import com.example.Employee_Payroll.dto.request.EmployeeCreateRequestDto;
import com.example.Employee_Payroll.dto.response.BonusCalculationDto;
import com.example.Employee_Payroll.dto.response.EmployeeResponseDto;
import com.example.Employee_Payroll.dto.response.SalaryBreakDownDto;
import com.example.Employee_Payroll.entity.Employee;
import com.example.Employee_Payroll.exceptions.EmployeeNotFoundException;
import com.example.Employee_Payroll.exceptions.IllegalArgumentException;
import com.example.Employee_Payroll.mapper.EmployeeMapper;
import com.example.Employee_Payroll.repository.EmployeeRepository;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockedStatic;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

/**
 * Unit tests for EmployeeService aligned with actual DTOs/entity.
 */
@ExtendWith(MockitoExtension.class)
class EmployeeServiceTest {

    @Mock
    private EmployeeRepository employeeRepository;

    @InjectMocks
    private EmployeeService employeeService;

    // ----------------------------------------------------------------------
    // createEmployee
    // ----------------------------------------------------------------------
    @Test
    @DisplayName("createEmployee: success -> maps, validates, saves, and maps response")
    void createEmployee_success() throws IllegalArgumentException {
        EmployeeCreateRequestDto requestDto = mock(EmployeeCreateRequestDto.class);
        Employee employee = mock(Employee.class);
        Employee saved = mock(Employee.class);
        EmployeeResponseDto response = mock(EmployeeResponseDto.class);

        try (MockedStatic<EmployeeMapper> mapper = Mockito.mockStatic(EmployeeMapper.class)) {
            mapper.when(() -> EmployeeMapper.requestDtoToEntity(requestDto)).thenReturn(employee);
            doNothing().when(employee).validate();
            when(employeeRepository.save(employee)).thenReturn(saved);
            mapper.when(() -> EmployeeMapper.entityToResponseDto(saved)).thenReturn(response);

            EmployeeResponseDto result = employeeService.createEmployee(requestDto);

            assertSame(response, result);
            verify(employeeRepository).save(employee);
            mapper.verify(() -> EmployeeMapper.requestDtoToEntity(requestDto), times(1));
            mapper.verify(() -> EmployeeMapper.entityToResponseDto(saved), times(1));
        }
    }

    @Test
    @DisplayName("createEmployee: validation fails -> throws custom IllegalArgumentException")
    void createEmployee_validationFails_throws() throws IllegalArgumentException {
        EmployeeCreateRequestDto requestDto = mock(EmployeeCreateRequestDto.class);
        Employee employee = mock(Employee.class);

        try (MockedStatic<EmployeeMapper> mapper = Mockito.mockStatic(EmployeeMapper.class)) {
            mapper.when(() -> EmployeeMapper.requestDtoToEntity(requestDto)).thenReturn(employee);
            doThrow(new IllegalArgumentException("invalid")).when(employee).validate();

            assertThrows(IllegalArgumentException.class, () -> employeeService.createEmployee(requestDto));
            verify(employeeRepository, never()).save(any());
            mapper.verify(() -> EmployeeMapper.entityToResponseDto(any()), never());
        }
    }

    // ----------------------------------------------------------------------
    // getEmployeeById
    // ----------------------------------------------------------------------
    @Test
    @DisplayName("getEmployeeById: found -> maps entity to response")
    void getEmployeeById_success() throws EmployeeNotFoundException {
        Employee employee = mock(Employee.class);
        EmployeeResponseDto response = mock(EmployeeResponseDto.class);
        when(employeeRepository.findById(1L)).thenReturn(Optional.of(employee));

        try (MockedStatic<EmployeeMapper> mapper = Mockito.mockStatic(EmployeeMapper.class)) {
            mapper.when(() -> EmployeeMapper.entityToResponseDto(employee)).thenReturn(response);

            EmployeeResponseDto result = employeeService.getEmployeeById(1L);
            assertSame(response, result);
            verify(employeeRepository).findById(1L);
            mapper.verify(() -> EmployeeMapper.entityToResponseDto(employee), times(1));
        }
    }

    @Test
    @DisplayName("getEmployeeById: not found -> throws EmployeeNotFoundException")
    void getEmployeeById_notFound_throws() {
        when(employeeRepository.findById(999L)).thenReturn(Optional.empty());
        assertThrows(EmployeeNotFoundException.class, () -> employeeService.getEmployeeById(999L));
        verify(employeeRepository).findById(999L);
    }

    // ----------------------------------------------------------------------
    // getAllEmployees
    // ----------------------------------------------------------------------
    @Test
    @DisplayName("getAllEmployees: maps each entity to response DTO")
    void getAllEmployees_success() {
        Employee e1 = mock(Employee.class);
        Employee e2 = mock(Employee.class);
        when(employeeRepository.findAll()).thenReturn(Arrays.asList(e1, e2));

        EmployeeResponseDto d1 = mock(EmployeeResponseDto.class);
        EmployeeResponseDto d2 = mock(EmployeeResponseDto.class);

        try (MockedStatic<EmployeeMapper> mapper = Mockito.mockStatic(EmployeeMapper.class)) {
            mapper.when(() -> EmployeeMapper.entityToResponseDto(e1)).thenReturn(d1);
            mapper.when(() -> EmployeeMapper.entityToResponseDto(e2)).thenReturn(d2);

            List<EmployeeResponseDto> result = employeeService.getAllEmployees();

            assertEquals(2, result.size());
            assertSame(d1, result.get(0));
            assertSame(d2, result.get(1));
            verify(employeeRepository).findAll();
            mapper.verify(() -> EmployeeMapper.entityToResponseDto(e1), times(1));
            mapper.verify(() -> EmployeeMapper.entityToResponseDto(e2), times(1));
        }
    }

    // ----------------------------------------------------------------------
    // deleteEmployee
    // ----------------------------------------------------------------------
    @Test
    @DisplayName("deleteEmployee: found -> deletes by id")
    void deleteEmployee_success() throws EmployeeNotFoundException {
        Employee existing = mock(Employee.class);
        Long id = 10L;
        when(employeeRepository.findById(id)).thenReturn(Optional.of(existing));

        employeeService.deleteEmployee(id);

        verify(employeeRepository).findById(id);
        verify(employeeRepository).deleteById(id);
    }

    @Test
    @DisplayName("deleteEmployee: not found -> throws EmployeeNotFoundException")
    void deleteEmployee_notFound_throws() {
        when(employeeRepository.findById(77L)).thenReturn(Optional.empty());
        assertThrows(EmployeeNotFoundException.class, () -> employeeService.deleteEmployee(77L));
        verify(employeeRepository).findById(77L);
        verify(employeeRepository, never()).deleteById(anyLong());
    }

    // ----------------------------------------------------------------------
    // updateEmployee
    // ----------------------------------------------------------------------
    @Test
    @DisplayName("updateEmployee: not found -> throws EmployeeNotFoundException")
    void updateEmployee_notFound_throws() {
        when(employeeRepository.findById(5L)).thenReturn(Optional.empty());
        assertThrows(EmployeeNotFoundException.class,
                () -> employeeService.updateEmployee(5L, mock(EmployeeCreateRequestDto.class)));
        verify(employeeRepository).findById(5L);
        verify(employeeRepository, never()).save(any());
    }

    @Test
    @DisplayName("updateEmployee: success with all fields present -> sets fields, validates, saves, maps")
    void updateEmployee_success_allFields() throws IllegalArgumentException, EmployeeNotFoundException {
        Long id = 2L;
        Employee existing = mock(Employee.class);
        when(employeeRepository.findById(id)).thenReturn(Optional.of(existing));

        EmployeeCreateRequestDto dto = mock(EmployeeCreateRequestDto.class);
        when(dto.getName()).thenReturn("John Doe");
        when(dto.getBasicSalary()).thenReturn(50000.0);
        when(dto.getDepartment()).thenReturn("IT");
        when(dto.getExpYrs()).thenReturn(6);

        doNothing().when(existing).validate();

        Employee saved = mock(Employee.class);
        when(employeeRepository.save(existing)).thenReturn(saved);

        EmployeeResponseDto response = mock(EmployeeResponseDto.class);
        try (MockedStatic<EmployeeMapper> mapper = Mockito.mockStatic(EmployeeMapper.class)) {
            mapper.when(() -> EmployeeMapper.entityToResponseDto(saved)).thenReturn(response);

            EmployeeResponseDto result = employeeService.updateEmployee(id, dto);

            assertSame(response, result);
            verify(existing).setName("John Doe");
            verify(existing).setBasicSalary(50000.0);
            verify(existing).setDepartment("IT");
            verify(existing).setExpYrs(6);
            verify(existing).validate();
            verify(employeeRepository).save(existing);
            mapper.verify(() -> EmployeeMapper.entityToResponseDto(saved), times(1));
        }
    }

    @Test
    @DisplayName("updateEmployee: partial fields (nulls) -> only non-null setters invoked")
    void updateEmployee_success_partialFields() throws IllegalArgumentException, EmployeeNotFoundException {
        Long id = 3L;
        Employee existing = mock(Employee.class);
        when(employeeRepository.findById(id)).thenReturn(Optional.of(existing));

        EmployeeCreateRequestDto dto = mock(EmployeeCreateRequestDto.class);
        // Provide only name and department; leave salary & expYrs null
        when(dto.getName()).thenReturn("Alice");
        when(dto.getDepartment()).thenReturn("HR");
        when(dto.getBasicSalary()).thenReturn(null);
        when(dto.getExpYrs()).thenReturn(null);

        doNothing().when(existing).validate();

        Employee saved = mock(Employee.class);
        when(employeeRepository.save(existing)).thenReturn(saved);
        EmployeeResponseDto response = mock(EmployeeResponseDto.class);

        try (MockedStatic<EmployeeMapper> mapper = Mockito.mockStatic(EmployeeMapper.class)) {
            mapper.when(() -> EmployeeMapper.entityToResponseDto(saved)).thenReturn(response);

            EmployeeResponseDto result = employeeService.updateEmployee(id, dto);

            assertSame(response, result);
            verify(existing).setName("Alice");
            verify(existing).setDepartment("HR");
            verify(existing, never()).setBasicSalary(anyDouble());
            verify(existing, never()).setExpYrs(anyInt());
            verify(existing).validate();
            verify(employeeRepository).save(existing);
        }
    }

    @Test
    @DisplayName("updateEmployee: validation fails -> throws custom IllegalArgumentException")
    void updateEmployee_validationFails_throws() throws IllegalArgumentException {
        Long id = 4L;
        Employee existing = mock(Employee.class);
        when(employeeRepository.findById(id)).thenReturn(Optional.of(existing));

        EmployeeCreateRequestDto dto = mock(EmployeeCreateRequestDto.class);
        when(dto.getName()).thenReturn("Bob");
        when(dto.getBasicSalary()).thenReturn(45000.0);
        when(dto.getDepartment()).thenReturn("Ops");
        when(dto.getExpYrs()).thenReturn(2);

        doThrow(new IllegalArgumentException("bad data")).when(existing).validate();

        assertThrows(IllegalArgumentException.class, () -> employeeService.updateEmployee(id, dto));
        verify(employeeRepository, never()).save(any());
    }

    // ----------------------------------------------------------------------
    // getSalaryBreaKDown
    // ----------------------------------------------------------------------
    @Test
    @DisplayName("getSalaryBreaKDown: success -> computes HRA, PF, gross correctly")
    void getSalaryBreakDown_success() throws EmployeeNotFoundException {
        Long id = 8L;
        Employee emp = mock(Employee.class);
        when(employeeRepository.findById(id)).thenReturn(Optional.of(emp));
        when(emp.getId()).thenReturn(id);
        when(emp.getBasicSalary()).thenReturn(1000.0);

        SalaryBreakDownDto dto = employeeService.getSalaryBreaKDown(id);

        assertEquals(id, dto.getEmployeeId());
        assertEquals(1000.0, dto.getBasicSalary());
        assertEquals(200.0, dto.getHra());          // 20% of basic
        assertEquals(1200.0, dto.getPf());          // 120% of basic
        assertEquals(0.0, dto.getGrossSalary());    // basic + hra - pf
        verify(employeeRepository).findById(id);
    }

    @Test
    @DisplayName("getSalaryBreaKDown: not found -> throws EmployeeNotFoundException")
    void getSalaryBreakDown_notFound_throws() {
        when(employeeRepository.findById(88L)).thenReturn(Optional.empty());
        assertThrows(EmployeeNotFoundException.class, () -> employeeService.getSalaryBreaKDown(88L));
        verify(employeeRepository).findById(88L);
    }

    // ----------------------------------------------------------------------
    // getBonusDetailsByID
    // ----------------------------------------------------------------------
    @Test
    @DisplayName("getBonusDetailsByID: expYrs >= 5 -> 15% bonus")
    void getBonusDetails_expGte5() throws EmployeeNotFoundException {
        Long id = 11L;
        Employee emp = mock(Employee.class);
        when(employeeRepository.findById(id)).thenReturn(Optional.of(emp));
        when(emp.getId()).thenReturn(id);
        when(emp.getExpYrs()).thenReturn(5);
        when(emp.getBasicSalary()).thenReturn(1000.0);

        BonusCalculationDto dto = employeeService.getBonusDetailsByID(id);

        assertEquals(id, dto.getEmployeeId());
        assertEquals(5, dto.getExpYrs());
        assertEquals(150.0, dto.getBonusAmount());            // 15% of 1000
        assertEquals(1150.0, dto.getFinalSalaryAfterBonus()); // 1000 + 150
        verify(employeeRepository).findById(id);
    }

    @Test
    @DisplayName("getBonusDetailsByID: expYrs < 5 -> 5% bonus")
    void getBonusDetails_expLt5() throws EmployeeNotFoundException {
        Long id = 12L;
        Employee emp = mock(Employee.class);
        when(employeeRepository.findById(id)).thenReturn(Optional.of(emp));
        when(emp.getId()).thenReturn(id);
        when(emp.getExpYrs()).thenReturn(3);
        when(emp.getBasicSalary()).thenReturn(800.0);

        BonusCalculationDto dto = employeeService.getBonusDetailsByID(id);

        assertEquals(id, dto.getEmployeeId());
        assertEquals(3, dto.getExpYrs());
        assertEquals(40.0, dto.getBonusAmount());             // 5% of 800
        assertEquals(840.0, dto.getFinalSalaryAfterBonus());  // 800 + 40
        verify(employeeRepository).findById(id);
    }

    @Test
    @DisplayName("getBonusDetailsByID: not found -> throws EmployeeNotFoundException")
    void getBonusDetails_notFound_throws() {
        when(employeeRepository.findById(101L)).thenReturn(Optional.empty());
        assertThrows(EmployeeNotFoundException.class, () -> employeeService.getBonusDetailsByID(101L));
        verify(employeeRepository).findById(101L);
    }
}
