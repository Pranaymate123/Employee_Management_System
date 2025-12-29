package com.example.Employee_Payroll.mapper;

import com.example.Employee_Payroll.dto.request.EmployeeCreateRequestDto;
import com.example.Employee_Payroll.dto.response.EmployeeResponseDto;
import com.example.Employee_Payroll.entity.Employee;

public class EmployeeMapper {
	
	public static Employee requestDtoToEntity(EmployeeCreateRequestDto requestDto)
	{
		Employee employee = new Employee();
		employee.setName(requestDto.getName());
		employee.setBasicSalary(requestDto.getBasicSalary());
		employee.setDepartment(requestDto.getDepartment());
		employee.setExpYrs(requestDto.getExpYrs());
		
		return employee;
	}
	
	public static EmployeeResponseDto entityToResponseDto(Employee employee)
	{
		EmployeeResponseDto responseDto= new EmployeeResponseDto();
		responseDto.setId(employee.getId());
		responseDto.setName(employee.getName());
		responseDto.setExpYrs(employee.getExpYrs());
		responseDto.setBasicSalary(employee.getBasicSalary());
		responseDto.setDepartment(employee.getDepartment());
		
		return responseDto;
	}

}
