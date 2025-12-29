package com.example.Employee_Payroll.dto.response;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class SalaryBreakDownDto {
	
	private Long employeeId;
	
	private Double basicSalary;
	
	private Double hra;
	
	private Double pf;
	
	private Double grossSalary;

}
