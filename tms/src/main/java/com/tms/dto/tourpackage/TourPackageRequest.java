package com.tms.dto.tourpackage;

import java.math.BigDecimal;
import java.util.Set;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record TourPackageRequest(
	@NotBlank 
	@Size(max = 150) 
	String title,

	@NotBlank 
	String description,
  
	@NotNull 
	@Min(1) 
	Integer durationDays,

	@NotNull 
	@DecimalMin("0.00") 
	BigDecimal basePriceMmk,

	@NotEmpty 
	Set<@NotNull Long> destinationIds
		) {
		
}
