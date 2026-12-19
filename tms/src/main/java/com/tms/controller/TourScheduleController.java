package com.tms.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.tms.dto.tourpackage.TourScheduleRequest;
import com.tms.dto.tourpackage.TourScheduleResponse;

import com.tms.service.TourScheduleService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/v1")
public class TourScheduleController {
	private final TourScheduleService tourScheduleService;
	public TourScheduleController(TourScheduleService tourScheduleService) {
		this.tourScheduleService = tourScheduleService;
	}
	
	@PostMapping("/tour-packages/{packageId}/schedules")
	public ResponseEntity<TourScheduleResponse> create(@PathVariable Long packageId,@Valid @RequestBody TourScheduleRequest request){
		TourScheduleResponse createdTourSchedule = this.tourScheduleService.create(packageId, request);
		return ResponseEntity.status(HttpStatus.CREATED).body(createdTourSchedule);
	}
	
	@GetMapping("/tour-packages/{packageId}/schedules")
	public ResponseEntity<List<TourScheduleResponse>> listByPackage(@PathVariable Long packageId){
		List<TourScheduleResponse> scheduleList = this.tourScheduleService.listByPackage(packageId);
		return ResponseEntity.ok(scheduleList);
	}
	
	@PutMapping("/tour-schedules/{scheduleId}")
	public ResponseEntity<TourScheduleResponse> update(@PathVariable Long scheduleId,@Valid @RequestBody TourScheduleRequest request){
		TourScheduleResponse updatedSchedule = this.tourScheduleService.update(scheduleId, request);
		return ResponseEntity.ok(updatedSchedule);
	}
	
	@DeleteMapping("/tour-schedules/{scheduleId}")
	public ResponseEntity<Void> delete(@PathVariable Long scheduleId){
		this.tourScheduleService.delete(scheduleId);
		return ResponseEntity.noContent().build();
		
	}
}
