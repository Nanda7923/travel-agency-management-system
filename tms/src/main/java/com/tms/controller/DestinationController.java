package com.tms.controller;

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
import com.tms.dto.destination.DestinationRequest;
import com.tms.dto.destination.DestinationResponse;
import com.tms.service.DestinationService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/v1/destinations")
public class DestinationController {
	private final DestinationService destinationService;
	public DestinationController(DestinationService destinationService) {
		this.destinationService = destinationService;
	}
	
	@PostMapping
	public ResponseEntity<DestinationResponse> create(@Valid @RequestBody DestinationRequest request){
		DestinationResponse createdDestination = this.destinationService.create(request);
		URI location = ServletUriComponentsBuilder
                .fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(createdDestination.id())
                .toUri();

        return ResponseEntity.created(location).body(createdDestination);
	}
	
	@GetMapping
	 public ResponseEntity<PageResponse<DestinationResponse>> search(
	            @RequestParam(required = false) String keyword,
	            @RequestParam(required = false) String country,
	            @PageableDefault(size = 10, sort = "name") Pageable pageable) {

	        PageResponse<DestinationResponse> destinations = destinationService.search(keyword, country, pageable);

	        return ResponseEntity.ok(destinations);
	 }
	
	@GetMapping("/{id}")
    public ResponseEntity<DestinationResponse> getById(@PathVariable Long id) {

        DestinationResponse destination = destinationService.getById(id);

        return ResponseEntity.ok(destination);
    }
	
	@PutMapping("/{id}")
    public ResponseEntity<DestinationResponse> update(@PathVariable Long id,@Valid @RequestBody DestinationRequest request) {

        DestinationResponse updated = destinationService.update(id, request);

        return ResponseEntity.ok(updated);
    }
	
	@DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(
            @PathVariable Long id) {

        destinationService.delete(id);

        return ResponseEntity.noContent().build();
    }
	
}
