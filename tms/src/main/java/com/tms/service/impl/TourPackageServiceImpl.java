package com.tms.service.impl;

import java.math.BigDecimal;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.tms.dto.common.PageResponse;
import com.tms.dto.tourpackage.TourPackageRequest;
import com.tms.dto.tourpackage.TourPackageResponse;
import com.tms.entity.Destination;
import com.tms.entity.TourPackage;
import com.tms.entity.TourSchedule;
import com.tms.exception.BadRequestException;
import com.tms.exception.DuplicateResourceException;
import com.tms.repository.DestinationRepository;
import com.tms.repository.TourPackageRepository;
import com.tms.repository.TourPackageSpecification;
import com.tms.repository.TourScheduleRepository;
import com.tms.service.TourPackageService;
import com.tms.util.LookupUtil;

@Service
public class TourPackageServiceImpl implements TourPackageService {

	private final TourPackageRepository tourPackageRepository;
	private final DestinationRepository destinationRepository;
	private final TourScheduleRepository tourScheduleRepository;

	public TourPackageServiceImpl(TourPackageRepository tourPackageRepository,
									DestinationRepository destinationRepository, 
									TourScheduleRepository tourScheduleRepository) {
		
		this.tourPackageRepository = tourPackageRepository;
		this.destinationRepository = destinationRepository;
		this.tourScheduleRepository = tourScheduleRepository;
		
	}
	
	private Set<Destination> resolveActiveDestinations(Set<Long> destinationIds) {

	    Set<Destination> destinations = new LinkedHashSet<>();

	    for (Long destinationId : destinationIds) {

	        Destination destination = LookupUtil.findActiveOrThrow(destinationId, destinationRepository::findByIdAndActiveTrue, "Destination");

	        destinations.add(destination);
	    }

	    return destinations;
	}

	@Override
	@Transactional
	public TourPackageResponse create(TourPackageRequest request) {
		String title = request.title().trim();
		String description = request.description().trim();
		Integer durationDays = request.durationDays();
		BigDecimal basePriceMmk = request.basePriceMmk();
		Set<Long> destinationIds = request.destinationIds();

		boolean existingTourPackage = this.tourPackageRepository.existsByTitleIgnoreCaseAndActiveTrue(title);
		if (existingTourPackage) {
			throw new DuplicateResourceException("This tourpackage already exists!");
		}

		Set<Destination> destinationList = this.resolveActiveDestinations(destinationIds);
		

		TourPackage tourPackage = new TourPackage(title, description, durationDays, basePriceMmk);
		tourPackage.replaceDestinations(destinationList);

		TourPackage saveTourPackage = this.tourPackageRepository.save(tourPackage);

		return TourPackageResponse.from(saveTourPackage);
	}

	@Override
	@Transactional(readOnly = true)
	public PageResponse<TourPackageResponse> search(String keyword, Long destinationId, BigDecimal minPrice,
			BigDecimal maxPrice, Integer minDuration, Integer maxDuration, Boolean hasAvailableSeats,
			Pageable pageable) {

		String searchKeyword = keyword == null ? "" : keyword.trim();
		if (minPrice != null && maxPrice != null && minPrice.compareTo(maxPrice) > 0) {
		    throw new BadRequestException("minPrice cannot be greater than maxPrice");
		}
		if (minDuration != null && maxDuration != null && minDuration > maxDuration) {
		    throw new BadRequestException("minDuration cannot be greater than maxDuration");
		}
		Specification<TourPackage> specification = TourPackageSpecification.filterBy(searchKeyword, destinationId,
													minPrice, maxPrice, minDuration, maxDuration, hasAvailableSeats);
		
		Page<TourPackage> packagePage = this.tourPackageRepository.findAll(specification, pageable);
		if (packagePage.isEmpty()) {
		    return PageResponse.from(
		            packagePage.map(TourPackageResponse::from)
		    );
		}

		List<Long> ids = packagePage.getContent()
							        .stream()
							        .map(TourPackage::getId)
							        .toList();

		Map<Long, TourPackage> groupById =tourPackageRepository.findAllByIdIn(ids)
													              .stream()
													              .collect(Collectors.toMap(
													                      TourPackage::getId,
													                      Function.identity()
													               ));

		Page<TourPackageResponse> responsePage = packagePage.map(pkg -> TourPackageResponse.from(groupById.get(pkg.getId())));

		return PageResponse.from(responsePage);
	}

	@Override
	@Transactional(readOnly = true)
	public TourPackageResponse getById(Long id) {
		TourPackage tourPackage = LookupUtil.findActiveOrThrow(id, tourPackageRepository::findWithDestinationsByIdAndActiveTrue, "TourPackage");
		List<TourSchedule> schedules = tourScheduleRepository.findAllByTourPackageIdAndActiveTrueOrderByDepartureDateAsc(id);

	    return TourPackageResponse.from(tourPackage, schedules);
		
	}

	@Override
	@Transactional
	public TourPackageResponse update(Long id, TourPackageRequest request) {
		TourPackage tourPackage = LookupUtil.findActiveOrThrow(id, tourPackageRepository::findByIdAndActiveTrue, "TourPackage");
		String title = request.title().trim();
		String description = request.description().trim();
		Integer durationDays = request.durationDays();
		BigDecimal basePriceMmk = request.basePriceMmk();
		Set<Long> destinationIds = request.destinationIds();

		boolean duplicateTitle = this.tourPackageRepository.existsByTitleIgnoreCaseAndActiveTrueAndIdNot(title, id);
		if (duplicateTitle) {
			throw new DuplicateResourceException("This Title has already exists!");
		}
		Set<Destination> destinations = this.resolveActiveDestinations(destinationIds);
		tourPackage.setTitle(title);
		tourPackage.setDescription(description);
		tourPackage.setDurationDays(durationDays);
		tourPackage.setBasePriceMmk(basePriceMmk);
		tourPackage.replaceDestinations(destinations);

		TourPackage updatedTourPackage = this.tourPackageRepository.saveAndFlush(tourPackage);
		return TourPackageResponse.from(updatedTourPackage);
	}

	@Override
	@Transactional
	public void delete(Long id) {
		TourPackage tourPackage = LookupUtil.findActiveOrThrow(id, tourPackageRepository::findByIdAndActiveTrue, "TourPackage");
		tourPackage.softDelete();
	}

}
