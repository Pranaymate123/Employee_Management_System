package com.example.Employee_Payroll.entity;

import org.springframework.web.bind.MethodArgumentNotValidException;

import com.example.Employee_Payroll.exceptions.IllegalArgumentException;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name="emp")
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class Employee {
	
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;
	
	@NotBlank(message = "Name must not be blank")
	@Column(nullable = false)
	private String name;
	
	@NotBlank(message = "Department Must Not Be Blank")
	@Column(nullable = false)
	private String department;
	
	@Positive(message = "Salary must not be zero or neagative")
	private Double basicSalary;
	
	@PositiveOrZero(message = "Exp yrs must not be negative")
	private Integer expYrs;
	
	public void validate() throws IllegalArgumentException
	{
		if(this.getName()==null || this.getName().trim().isEmpty())
		{
			throw new IllegalArgumentException("Invalid name");
		}
		if(this.getDepartment()==null || this.getDepartment().trim().isEmpty())
		{
			throw new IllegalArgumentException("Invalid Department Name");
		}
		
		if( this.getBasicSalary() <=0)
		{
			throw new IllegalArgumentException("Employee's Basic Salary Must be Positive");
		}
		
		if(this.getExpYrs()<0)
		{
			throw new IllegalArgumentException("Employee's Experience Can't be negative");
		}
		
	}
}
