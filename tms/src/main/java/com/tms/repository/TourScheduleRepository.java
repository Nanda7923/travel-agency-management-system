package com.tms.repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.tms.entity.TourSchedule;

public interface TourScheduleRepository extends JpaRepository<TourSchedule, Long> {
	Optional<TourSchedule> findByIdAndActiveTrue(Long id);
	List<TourSchedule> findAllByTourPackageIdAndActiveTrueOrderByDepartureDateAsc(Long tourPackageId);
	boolean existsByTourPackageIdAndDepartureDateAndActiveTrue(Long tourPackageId, LocalDate departureDate);
	boolean existsByTourPackageIdAndDepartureDateAndActiveTrueAndIdNot(Long tourPackageId, LocalDate departureDate, Long id);
}
