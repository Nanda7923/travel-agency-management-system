package com.tms.dto.destination;

import java.math.BigDecimal;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record DestinationRequest(
		@NotBlank 
		@Size(max = 150) 
		String name,

		@Size(max = 100) 
		String region,
 
		@NotBlank 
		@Size(max = 100) 
		String country,

		@NotBlank 
		String description,
		  
		@NotNull 
		@DecimalMin("-90.0") 
		@DecimalMax("90.0") 
		BigDecimal latitude,
		  
		@NotNull 
		@DecimalMin("-180.0") 
		@DecimalMax("180.0") 
		BigDecimal longitude
		){
	
}
