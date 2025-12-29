package com.example.Employee_Payroll.dto.request;

import jakarta.persistence.Column;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class EmployeeCreateRequestDto {
	
	@NotBlank(message = "Name must not be blank")
	private String name;
	
	@NotBlank(message = "Department Must Not Be Blank")
	private String department;
	
	@Positive(message = "Salary must not be zero or neagative")
	private Double basicSalary;
	
	@PositiveOrZero(message = "Exp yrs must not be negative")
	private Integer expYrs;
	
}
