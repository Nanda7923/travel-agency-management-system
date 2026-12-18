package com.tms.dto.tourpackage;

import java.time.LocalDate;

import com.tms.entity.ScheduleStatus;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

public record TourScheduleRequest(
		@NotNull LocalDate departureDate,

		@NotNull LocalDate returnDate,

		@NotNull @Min(1) Integer totalCapacity,

		ScheduleStatus status) {

}
