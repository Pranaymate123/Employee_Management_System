package com.example.Employee_Payroll.dto.response;


import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class EmployeeResponseDto {

	private Long id;
	
	private String name;

	private String department;

	private Double basicSalary;

	private Integer expYrs;
}
