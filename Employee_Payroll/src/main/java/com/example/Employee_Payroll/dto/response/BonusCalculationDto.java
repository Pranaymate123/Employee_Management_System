package com.example.Employee_Payroll.dto.response;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class BonusCalculationDto {
	
	private Long employeeId;
	
	private Integer expYrs;
	
	private Double bonusAmount;
	
	private Double finalSalaryAfterBonus;

}
