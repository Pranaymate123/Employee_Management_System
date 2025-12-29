package com.example.Employee_Payroll.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.example.Employee_Payroll.dto.request.EmployeeCreateRequestDto;
import com.example.Employee_Payroll.dto.response.BonusCalculationDto;
import com.example.Employee_Payroll.dto.response.EmployeeResponseDto;
import com.example.Employee_Payroll.dto.response.SalaryBreakDownDto;
import com.example.Employee_Payroll.exceptions.EmployeeNotFoundException;
import com.example.Employee_Payroll.exceptions.IllegalArgumentException;
import com.example.Employee_Payroll.service.EmployeeService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/employee")
public class EmployeeController {
		
	@Autowired
	private EmployeeService employeeService;
	
	@PostMapping
	public ResponseEntity<EmployeeResponseDto> createEmployee(@Valid @RequestBody EmployeeCreateRequestDto requestDto) throws IllegalArgumentException
	{
		return ResponseEntity.status(201).body(employeeService.createEmployee(requestDto));
	}
	
	@GetMapping("/{id}")
	public ResponseEntity<EmployeeResponseDto> getEmployeeById(@PathVariable Long id) throws EmployeeNotFoundException
	{
		return ResponseEntity.status(200).body(employeeService.getEmployeeById(id));
	}
	
	
	@GetMapping
	public ResponseEntity<List<EmployeeResponseDto>> getAllEmployees()
	{
		return ResponseEntity.status(200).body(employeeService.getAllEmployees());
	}
	
	@DeleteMapping("/{id}")
	public ResponseEntity<Void> deleteEmployee(@PathVariable Long id) throws EmployeeNotFoundException
	{
		employeeService.deleteEmployee(id);
		return ResponseEntity.status(204).build();
	}
	
	@PutMapping("/{id}")
	public ResponseEntity<EmployeeResponseDto> updateEmployee(@PathVariable Long id, @RequestBody EmployeeCreateRequestDto requestDto) throws EmployeeNotFoundException, IllegalArgumentException
	{
		return ResponseEntity.status(200).body(employeeService.updateEmployee(id, requestDto));
	}
	
	@GetMapping("/{id}/salary-breakdown")
	public ResponseEntity<SalaryBreakDownDto> getSalaryBreakDownById(@PathVariable Long id) throws EmployeeNotFoundException
	{
		return ResponseEntity.status(200).body(employeeService.getSalaryBreaKDown(id));
	}
	
	@GetMapping("/{id}/bonus")
	public ResponseEntity<BonusCalculationDto> getBonusDetailsById(@PathVariable Long id) throws EmployeeNotFoundException
	{
		return ResponseEntity.status(200).body(employeeService.getBonusDetailsByID(id));
	}
	
	
}
