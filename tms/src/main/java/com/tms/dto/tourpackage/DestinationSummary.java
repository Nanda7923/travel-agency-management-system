package com.tms.dto.tourpackage;

import com.tms.entity.Destination;

public record DestinationSummary(Long id, String name, String region, String country) {
	public static DestinationSummary from(Destination destination) {
		return new DestinationSummary(
				destination.getId(),
	            destination.getName(),
	            destination.getRegion(),
	            destination.getCountry()
				);
	}
}
