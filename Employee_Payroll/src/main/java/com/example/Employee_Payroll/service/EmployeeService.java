package com.example.Employee_Payroll.service;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;

import com.example.Employee_Payroll.dto.request.EmployeeCreateRequestDto;
import com.example.Employee_Payroll.dto.response.BonusCalculationDto;
import com.example.Employee_Payroll.dto.response.EmployeeResponseDto;
import com.example.Employee_Payroll.dto.response.SalaryBreakDownDto;
import com.example.Employee_Payroll.entity.Employee;
import com.example.Employee_Payroll.exceptions.EmployeeNotFoundException;
import com.example.Employee_Payroll.exceptions.IllegalArgumentException;
import com.example.Employee_Payroll.mapper.EmployeeMapper;
import com.example.Employee_Payroll.repository.EmployeeRepository;

@Service
public class EmployeeService {
	
	@Autowired
	private EmployeeRepository  employeeRepository;
	

	public EmployeeResponseDto createEmployee(EmployeeCreateRequestDto requestDto) throws IllegalArgumentException
	{
		Employee employee=EmployeeMapper.requestDtoToEntity(requestDto);
		employee.validate();
		Employee savedEmployee=employeeRepository.save(employee);
		
		return EmployeeMapper.entityToResponseDto(savedEmployee);
	}
	
	public EmployeeResponseDto getEmployeeById(Long id) throws EmployeeNotFoundException 
	{
		Employee employee=employeeRepository.findById(id).orElseThrow(()->new EmployeeNotFoundException("Employee With Given Id :"+ id +" Not Found "));
		
		return EmployeeMapper.entityToResponseDto(employee);
	}
	
	public List<EmployeeResponseDto> getAllEmployees()
	{
		return employeeRepository.findAll()
				.stream()
				.map(e-> EmployeeMapper.entityToResponseDto(e))
				.toList();
	}
	
	public void deleteEmployee(Long id) throws EmployeeNotFoundException
	{
		Employee employee=employeeRepository.findById(id).orElseThrow(()->new EmployeeNotFoundException("Employee With Given Id :"+ id +" Not Found ")  );

		employeeRepository.deleteById(id);
	}
	
	public EmployeeResponseDto updateEmployee( Long id , EmployeeCreateRequestDto requestDto) throws EmployeeNotFoundException, IllegalArgumentException
	{
		Employee existingEmployee=employeeRepository.findById(id).orElseThrow(()->new EmployeeNotFoundException("Employee With Given Id :"+ id +" Not Found ")  );

		if(requestDto.getName()!=null)
			existingEmployee.setName(requestDto.getName());
		
		if(requestDto.getBasicSalary()!=null )
			existingEmployee.setBasicSalary(requestDto.getBasicSalary());
		
		if(requestDto.getDepartment()!=null)
			existingEmployee.setDepartment(requestDto.getDepartment());
		
		if(requestDto.getExpYrs()!=null  )
			existingEmployee.setExpYrs(requestDto.getExpYrs());
		
		
		existingEmployee.validate();
		
		return EmployeeMapper.entityToResponseDto(employeeRepository.save(existingEmployee));
			
	}
	
	public SalaryBreakDownDto getSalaryBreaKDown(Long id) throws EmployeeNotFoundException
	{
		Employee employee=employeeRepository.findById(id).orElseThrow(()->new EmployeeNotFoundException("Employee With Given Id :"+ id +" Not Found ") );
		
		double basicSalary = employee.getBasicSalary();
		double hra = basicSalary * 0.2;
		double pf = basicSalary * 1.2;
		double grossSalary = basicSalary  + hra - pf;
		
		return new SalaryBreakDownDto(employee.getId(),employee.getBasicSalary() , hra , pf , grossSalary);
	}
	
	public BonusCalculationDto getBonusDetailsByID(Long id) throws EmployeeNotFoundException
	{
		Employee employee=employeeRepository.findById(id).orElseThrow(()->new EmployeeNotFoundException("Employee With Given Id :"+ id +" Not Found "));	
		
		double bonus=0;
		if(employee.getExpYrs()>=5)
		{
			bonus=0.15 * employee.getBasicSalary();
		}
		else {
			bonus = 0.05 * employee.getBasicSalary();
		}
		
		double finalSalary = bonus + employee.getBasicSalary();
		
		return new BonusCalculationDto(employee.getId(), employee.getExpYrs() , bonus , finalSalary);
	}
	
}

