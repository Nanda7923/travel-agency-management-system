package com.tms.dto.destination;

import java.math.BigDecimal;
import java.time.Instant;

import com.tms.entity.Destination;

public record DestinationResponse(Long id, String name, String region, String country, String description, BigDecimal latitude, BigDecimal longitude, Instant createdAt, Instant updatedAt) {
	public static DestinationResponse from(Destination destination) {
        return new DestinationResponse(
            destination.getId(),
            destination.getName(),
            destination.getRegion(),
            destination.getCountry(),
            destination.getDescription(),
            destination.getLatitude(),
            destination.getLongitude(),
            destination.getCreatedAt(),
            destination.getUpdatedAt()
        );
    }
}
