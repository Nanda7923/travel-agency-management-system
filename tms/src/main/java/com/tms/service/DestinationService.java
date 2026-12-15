package com.tms.service;

import org.springframework.data.domain.Pageable;

import com.tms.dto.common.PageResponse;
import com.tms.dto.destination.DestinationRequest;
import com.tms.dto.destination.DestinationResponse;

public interface DestinationService {
	DestinationResponse create(DestinationRequest request);
	PageResponse<DestinationResponse> search(String keyword, String country, Pageable pageable);
	DestinationResponse getById(Long id);
	DestinationResponse update(Long id, DestinationRequest request);
	void delete(Long id);
}
