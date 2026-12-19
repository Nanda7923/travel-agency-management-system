package com.tms.service;

import java.math.BigDecimal;

import org.springframework.data.domain.Pageable;

import com.tms.dto.common.PageResponse;
import com.tms.dto.tourpackage.TourPackageRequest;
import com.tms.dto.tourpackage.TourPackageResponse;

public interface TourPackageService {
	TourPackageResponse create(TourPackageRequest request);
	PageResponse<TourPackageResponse> search(String keyword, Long destinationId, BigDecimal minPrice, BigDecimal maxPrice, Integer minDuration, Integer maxDuration, Boolean hasAvailableSeats, Pageable pageable);
	TourPackageResponse getById(Long id);
	TourPackageResponse update(Long id, TourPackageRequest request);
	void delete(Long id);
}
