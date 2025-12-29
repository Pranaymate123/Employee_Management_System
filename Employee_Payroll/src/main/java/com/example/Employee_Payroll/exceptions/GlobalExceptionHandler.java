package com.example.Employee_Payroll.exceptions;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import com.example.Employee_Payroll.dto.response.ErrorResposne;


@RestControllerAdvice
public class GlobalExceptionHandler {
	
	@ExceptionHandler({InvalidSalaryException.class , EmployeeNotFoundException.class, MethodArgumentNotValidException.class})
	public ResponseEntity<ErrorResposne> genericExceptionHandler(Exception ex)
	{
		ErrorResposne response = new ErrorResposne();
		response.setMessage(ex.getMessage());
		if(ex instanceof InvalidSalaryException)
		{
			response.setCode(HttpStatus.BAD_REQUEST);
		}
		else if(ex instanceof EmployeeNotFoundException)
		{
			response.setCode(HttpStatus.NOT_FOUND);
		}
		else if(ex instanceof MethodArgumentNotValidException)
		{
			response.setCode(HttpStatus.BAD_REQUEST);
		}
		
		return new ResponseEntity<ErrorResposne>(response, response.getCode());
	}
	
	@ExceptionHandler(IllegalArgumentException.class)
	public ResponseEntity<ErrorResposne> handleIllegalArgumentException( IllegalArgumentException ex)
	{
		ErrorResposne response = new ErrorResposne(ex.getMessage(),HttpStatus.BAD_REQUEST);
		
		return new ResponseEntity<ErrorResposne>(response,response.getCode());
	}
}




