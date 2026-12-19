package com.tms.dto.tourpackage;

import java.time.Instant;
import java.time.LocalDate;

import com.tms.entity.ScheduleStatus;
import com.tms.entity.TourSchedule;

public record TourScheduleResponse(Long id, Long tourPackageId, LocalDate departureDate, LocalDate returnDate,
		Integer totalCapacity, Integer availableSeats, ScheduleStatus status, Instant createdAt, Instant updatedAt) {
	public static TourScheduleResponse from(TourSchedule schedule) {
		return new TourScheduleResponse(
				schedule.getId(),
				schedule.getTourPackage().getId(),
				schedule.getDepartureDate(),
				schedule.getReturnDate(),
				schedule.getTotalCapacity(),
				schedule.getAvailableSeats(),
				schedule.getStatus(),
				schedule.getCreatedAt(),
				schedule.getUpdatedAt());
	}
}
