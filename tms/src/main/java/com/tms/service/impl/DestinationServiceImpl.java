package com.tms.service.impl;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.math.BigDecimal;

import org.springframework.stereotype.Service;

import com.tms.dto.common.PageResponse;
import com.tms.dto.destination.DestinationRequest;
import com.tms.dto.destination.DestinationResponse;
import com.tms.entity.Destination;
import com.tms.exception.DuplicateResourceException;
import com.tms.repository.DestinationRepository;
import com.tms.service.DestinationService;
import com.tms.util.LookupUtil;

import org.springframework.transaction.annotation.Transactional;

@Service
public class DestinationServiceImpl implements DestinationService {
	private final DestinationRepository destinationRepository;
	
	public DestinationServiceImpl(DestinationRepository destinationRepository) {
	    this.destinationRepository = destinationRepository;
	}
	
	private String normalizeOptional(String value) {
	    return (value == null || value.isBlank()) ? null : value.trim();
	}

	@Override
	@Transactional
	public DestinationResponse create(DestinationRequest request) {
		String name = request.name().trim();
		String region = normalizeOptional(request.region());
		String country = request.country().trim();
		String description = request.description().trim();
		BigDecimal latitude = request.latitude();
		BigDecimal longitude = request.longitude();
		
		boolean existingDestination = this.destinationRepository
											.existsByNameIgnoreCaseAndCountryIgnoreCaseAndActiveTrue(name, country);
		if(existingDestination) {
			throw new DuplicateResourceException("Destination already exists: " + name + " (" + country + ")");
		}
		
		Destination destination = new Destination(name,region,country,description, latitude, longitude);
		Destination savedDestination = this.destinationRepository.save(destination);

		return DestinationResponse.from(savedDestination);
	}

	@Override
	@Transactional(readOnly=true)
	public PageResponse<DestinationResponse> search(String keyword, String country, Pageable pageable) {
		String searchKeyword = keyword == null ? "" : keyword.trim();
		String searchCountry = country == null ? "" : country.trim();
		Page<Destination> destinations = this.destinationRepository.searchActiveDestinations(searchKeyword,searchCountry,pageable);
		Page<DestinationResponse> responsePage =destinations.map(DestinationResponse::from);
		return PageResponse.from(responsePage);
	}

	@Override
	@Transactional(readOnly=true)
	public DestinationResponse getById(Long id) {
		
		Destination destination = LookupUtil.findActiveOrThrow(id,destinationRepository::findByIdAndActiveTrue,"Destination");
		
		return DestinationResponse.from(destination);
	}

	@Override
	@Transactional
	public DestinationResponse update(Long id, DestinationRequest request) {
		
		Destination destination = LookupUtil.findActiveOrThrow(id,destinationRepository::findByIdAndActiveTrue,"Destination");
		
		String name = request.name().trim();
		String region = normalizeOptional(request.region());
		String country = request.country().trim();
		String description = request.description().trim();
		BigDecimal latitude = request.latitude();
		BigDecimal longitude = request.longitude();
		
		boolean nameChanged =destination.getName().equalsIgnoreCase(name);
		boolean countryChanged =destination.getCountry().equalsIgnoreCase(country);
		
		if(!nameChanged || !countryChanged) {
			boolean existingDestination = this.destinationRepository
											.existsByNameIgnoreCaseAndCountryIgnoreCaseAndActiveTrueAndIdNot(name, country,id);
			if(existingDestination) {
				throw new DuplicateResourceException("Destination already exists: " + name + " (" + country + ")");
			}
		}
		
		destination.setName(name);
	    destination.setRegion(region);
	    destination.setCountry(country);
	    destination.setDescription(description);
	    destination.setLatitude(latitude);
	    destination.setLongitude(longitude);

	    Destination updated = destinationRepository.saveAndFlush(destination);

	    return DestinationResponse.from(updated);
	}

	@Override
	@Transactional
	public void delete(Long id) {
		Destination destination = LookupUtil.findActiveOrThrow(id,destinationRepository::findByIdAndActiveTrue,"Destination");
		
		destination.softDelete();
	}

}
