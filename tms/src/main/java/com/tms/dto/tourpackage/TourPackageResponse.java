package com.tms.dto.tourpackage;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

import com.tms.entity.TourPackage;
import com.tms.entity.TourSchedule;

public record TourPackageResponse(Long id, String title, String description, Integer durationDays,
		BigDecimal basePriceMmk, List<DestinationSummary> destinations, List<TourScheduleResponse> schedules,
		Instant createdAt, Instant updatedAt) {
	public static TourPackageResponse from(TourPackage pkg) {
		return from(pkg, List.of());
	}

	public static TourPackageResponse from(
			TourPackage pkg,
			List<TourSchedule> schedules) {
		return new TourPackageResponse(
				pkg.getId(),
				pkg.getTitle(),
				pkg.getDescription(),
				pkg.getDurationDays(),
				pkg.getBasePriceMmk(),
				pkg.getDestinations()
						.stream()
						.map(DestinationSummary::from)
						.toList(),
				schedules.stream()
						.map(TourScheduleResponse::from)
						.toList(),
				pkg.getCreatedAt(),
				pkg.getUpdatedAt());
	}
}
