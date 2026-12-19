package com.tms.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import com.tms.entity.TourPackage;

public interface TourPackageRepository extends JpaRepository<TourPackage, Long>, JpaSpecificationExecutor<TourPackage> {
	Optional<TourPackage> findByIdAndActiveTrue(Long id);
	@EntityGraph(attributePaths = "destinations")
	Optional<TourPackage> findWithDestinationsByIdAndActiveTrue(Long id);
	@EntityGraph(attributePaths = "destinations")
	List<TourPackage> findAllByIdIn(List<Long> ids);
	boolean existsByTitleIgnoreCaseAndActiveTrue(String title);
	boolean existsByTitleIgnoreCaseAndActiveTrueAndIdNot(String title, Long id);
}
