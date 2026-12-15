package com.tms.repository;

import org.springframework.data.domain.Pageable;
import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.tms.entity.Destination;

public interface DestinationRepository extends JpaRepository<Destination,Long>{
	Optional<Destination> findByIdAndActiveTrue(Long id);
	boolean existsByNameIgnoreCaseAndCountryIgnoreCaseAndActiveTrue(String name, String country);
	boolean existsByNameIgnoreCaseAndCountryIgnoreCaseAndActiveTrueAndIdNot(String name, String country, Long id);
	@Query("""
		       SELECT d FROM Destination d
		       WHERE d.active = true
		         AND (:country = '' OR LOWER(d.country) = LOWER(:country))
		         AND (:keyword = ''
		              OR LOWER(d.name) LIKE LOWER(CONCAT('%', :keyword, '%'))
		              OR LOWER(COALESCE(d.region, '')) LIKE LOWER(CONCAT('%', :keyword, '%'))
		              OR LOWER(d.country) LIKE LOWER(CONCAT('%', :keyword, '%')))
		       """)
	Page<Destination> searchActiveDestinations(
	        @Param("keyword") String keyword,
	        @Param("country") String country,
	        Pageable pageable);
}
