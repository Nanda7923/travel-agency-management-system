package com.tms.service.impl;

import java.time.LocalDate;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.tms.dto.tourpackage.TourScheduleRequest;
import com.tms.dto.tourpackage.TourScheduleResponse;
import com.tms.entity.ScheduleStatus;
import com.tms.entity.TourPackage;
import com.tms.entity.TourSchedule;
import com.tms.exception.BadRequestException;
import com.tms.exception.DuplicateResourceException;
import com.tms.repository.TourPackageRepository;
import com.tms.repository.TourScheduleRepository;
import com.tms.service.TourScheduleService;
import com.tms.util.LookupUtil;



@Service
public class TourScheduleServiceImpl implements TourScheduleService {
	private final TourPackageRepository tourPackageRepository;
	private final TourScheduleRepository tourScheduleRepository;

	public TourScheduleServiceImpl(TourPackageRepository tourPackageRepository, TourScheduleRepository tourScheduleRepository) {	
		this.tourPackageRepository = tourPackageRepository;
		this.tourScheduleRepository = tourScheduleRepository;	
	}
	
	private void validateTourSchedule(LocalDate departureDate, LocalDate returnDate,Integer totalCapacity){
		if (departureDate == null || departureDate.isBefore(LocalDate.now())) {
	        throw new BadRequestException("Departure date cannot be in the past.");
	    }

	    if (returnDate == null || !returnDate.isAfter(departureDate)) {
	        throw new BadRequestException("Return date must be after departure date.");
	    }

	    if (totalCapacity == null || totalCapacity <= 0) {
	        throw new BadRequestException("Total capacity must be greater than zero.");
	    }
	    
	}
	
	private int calculateAvailableSeats(TourSchedule tourSchedule,Integer totalCapacity) {

	    int bookedSeats = tourSchedule.getTotalCapacity()- tourSchedule.getAvailableSeats();

	    if (totalCapacity < bookedSeats) {
	        throw new BadRequestException("Total capacity cannot be less than already booked seats.");
	    }

	    return totalCapacity - bookedSeats;
	}

	private void updateScheduleStatus( TourSchedule tourSchedule,ScheduleStatus status,int availableSeats) {
		if (status != null) {
	        if (status == ScheduleStatus.OPEN && availableSeats == 0) {
	            throw new BadRequestException("Cannot set schedule status to OPEN when no seats are available.");
	        }
	        tourSchedule.setStatus(status);
	    } else if (tourSchedule.getStatus() != ScheduleStatus.CANCELLED) {
	        tourSchedule.setStatus(availableSeats == 0? ScheduleStatus.FULL: ScheduleStatus.OPEN);
	    }
	}
	
	@Override
	@Transactional
	public TourScheduleResponse create(Long packageId, TourScheduleRequest request) {
		
		TourPackage tourPackage = LookupUtil.findActiveOrThrow(packageId, tourPackageRepository::findByIdAndActiveTrue, "TourPackage");
		
		LocalDate departureDate = request.departureDate();
		LocalDate returnDate = request.returnDate();
		Integer totalCapacity = request.totalCapacity();
			
		validateTourSchedule(departureDate,returnDate,totalCapacity);
		
		if (tourScheduleRepository.existsByTourPackageIdAndDepartureDateAndActiveTrue(packageId, departureDate)) {
	        throw new DuplicateResourceException("A tour schedule with this departure date already exists for this package.");
	    }

		TourSchedule tourSchedule = new TourSchedule(tourPackage,departureDate,returnDate,totalCapacity);
		TourSchedule saveSchedule = this.tourScheduleRepository.save(tourSchedule);
		return TourScheduleResponse.from(saveSchedule);
	}

	@Override
	@Transactional(readOnly = true)
	public List<TourScheduleResponse> listByPackage(Long packageId) {
		LookupUtil.findActiveOrThrow(packageId, tourPackageRepository::findByIdAndActiveTrue, "TourPackage");
		List<TourSchedule> tourScheduleList = this.tourScheduleRepository.findAllByTourPackageIdAndActiveTrueOrderByDepartureDateAsc(packageId);
		return tourScheduleList.stream()
							.map(TourScheduleResponse::from)
							.toList();
		
	}

	@Override
	@Transactional
	public TourScheduleResponse update(Long scheduleId, TourScheduleRequest request) {
		TourSchedule tourSchedule = LookupUtil.findActiveOrThrow(scheduleId, tourScheduleRepository::findByIdAndActiveTrue, "TourSchedule");
		
		LocalDate departureDate = request.departureDate();
		LocalDate returnDate = request.returnDate();
		Integer totalCapacity = request.totalCapacity();
		ScheduleStatus status = request.status();
		
		validateTourSchedule(departureDate,returnDate,totalCapacity);
		
		if (tourScheduleRepository.existsByTourPackageIdAndDepartureDateAndActiveTrueAndIdNot(tourSchedule.getTourPackage().getId(), departureDate,scheduleId)) {
	        throw new DuplicateResourceException("A tour schedule with this departure date already exists for this package.");
	    }
		
	    int availableSeats = calculateAvailableSeats(tourSchedule,totalCapacity);

	    tourSchedule.setDepartureDate(departureDate);
	    tourSchedule.setReturnDate(returnDate);
	    tourSchedule.setTotalCapacity(totalCapacity);
	    tourSchedule.setAvailableSeats(availableSeats);
	    
	    updateScheduleStatus(tourSchedule,status,availableSeats);
	    
	    TourSchedule updatedTourSchedule = this.tourScheduleRepository.saveAndFlush(tourSchedule);
	    return TourScheduleResponse.from(updatedTourSchedule);
	}

	@Override
	@Transactional
	public void delete(Long scheduleId) {
		TourSchedule tourSchedule = LookupUtil.findActiveOrThrow(scheduleId, tourScheduleRepository::findByIdAndActiveTrue, "TourSchedule");
		tourSchedule.softDelete();
	}

}
