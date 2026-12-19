package com.tms.controller;

import java.math.BigDecimal;
import java.net.URI;

import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import com.tms.dto.common.PageResponse;
import com.tms.dto.tourpackage.TourPackageRequest;
import com.tms.dto.tourpackage.TourPackageResponse;
import com.tms.service.TourPackageService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/v1/tour-packages")
public class TourPackageController {
	private final TourPackageService tourPackageService;
	public TourPackageController(TourPackageService tourPackageService) {
		this.tourPackageService = tourPackageService;
	}
	
	@PostMapping
	public ResponseEntity<TourPackageResponse> create(@Valid @RequestBody TourPackageRequest request){
		TourPackageResponse createdTourPackage = this.tourPackageService.create(request);
		URI location = ServletUriComponentsBuilder
                .fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(createdTourPackage.id())
                .toUri();
		return ResponseEntity.created(location).body(createdTourPackage);
	}
	
	@GetMapping
	public ResponseEntity<PageResponse<TourPackageResponse>> search(
															@RequestParam(required = false) String keyword,
															@RequestParam(required = false) Long destinationId,
															@RequestParam(required = false) BigDecimal minPrice,
															@RequestParam(required = false) BigDecimal maxPrice,
															@RequestParam(required = false) Integer minDuration,
															@RequestParam(required = false) Integer maxDuration,
															@RequestParam(required = false) Boolean hasAvailableSeats, 
												            @PageableDefault(size = 10, sort = "title") Pageable pageable){
		
		PageResponse<TourPackageResponse> tourPackagePage = this.tourPackageService.search(keyword, destinationId, minPrice, maxPrice, minDuration, maxDuration, hasAvailableSeats, pageable);
		
		return ResponseEntity.ok(tourPackagePage);
	}
	
	@GetMapping("/{id}")
	public ResponseEntity<TourPackageResponse> getById(@PathVariable Long id){
		TourPackageResponse tourPackage = this.tourPackageService.getById(id);
		return ResponseEntity.ok(tourPackage);
	}
	
	@PutMapping("/{id}")
	public ResponseEntity<TourPackageResponse> update(@PathVariable Long id,@Valid @RequestBody TourPackageRequest request){
		TourPackageResponse tourPackage = this.tourPackageService.update(id, request);
		return ResponseEntity.ok(tourPackage);
	}
	
	@DeleteMapping("/{id}")
	public ResponseEntity<Void> delete(@PathVariable Long id){
		this.tourPackageService.delete(id);
		return ResponseEntity.noContent().build();
	}
}
