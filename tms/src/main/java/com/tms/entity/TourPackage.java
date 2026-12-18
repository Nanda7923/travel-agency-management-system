package com.tms.entity;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.LinkedHashSet;
import java.util.Set;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinTable;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.Table;
import jakarta.persistence.JoinColumn;

@Entity
@Table(name = "tour_packages")
public class TourPackage extends BaseEntity {
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;
	
	@Column(nullable = false, length = 150)
	private String title;
	
	@Column(nullable = false, columnDefinition = "TEXT")
	private String description;
	
	@Column(name = "duration_days", nullable = false)
	private Integer durationDays;
	
	@Column(name = "base_price_mmk", nullable = false, precision = 12, scale = 2)
	private BigDecimal basePriceMmk;
	
	@ManyToMany
	@JoinTable(
	    name = "tour_package_destinations",
	    joinColumns = @JoinColumn(name = "tour_package_id"),
	    inverseJoinColumns = @JoinColumn(name = "destination_id")
	)
	private Set<Destination> destinations = new LinkedHashSet<>();
	public void replaceDestinations(Set<Destination> newDestinations) {
	    this.destinations.clear();

	    if (newDestinations != null) {
	        this.destinations.addAll(newDestinations);
	    }
	}
	
	@Column(name = "is_active", nullable = false)
	private boolean active = true;
	
	@Column(name = "deleted_at")
	private Instant deletedAt;
	
	
	public Long getId() {
		return id;
	}

	public String getTitle() {
		return title;
	}

	public void setTitle(String title) {
		this.title = title;
	}

	public String getDescription() {
		return description;
	}

	public void setDescription(String description) {
		this.description = description;
	}

	public Integer getDurationDays() {
		return durationDays;
	}

	public void setDurationDays(Integer durationDays) {
		this.durationDays = durationDays;
	}

	public BigDecimal getBasePriceMmk() {
		return basePriceMmk;
	}

	public void setBasePriceMmk(BigDecimal basePriceMmk) {
		this.basePriceMmk = basePriceMmk;
	}

	public Set<Destination> getDestinations() {
		return destinations;
	}

	public void setDestinations(Set<Destination> destinations) {
		this.destinations = destinations;
	}

	public boolean isActive() {
		return active;
	}

	public void setActive(boolean active) {
		this.active = active;
	}

	public Instant getDeletedAt() {
		return deletedAt;
	}

	public void setDeletedAt(Instant deletedAt) {
		this.deletedAt = deletedAt;
	}

	protected TourPackage() {}
	
	public TourPackage(String title,String description,Integer durationDays,BigDecimal basePriceMmk) {
		this.title = title;
		this.description = description;
		this.durationDays = durationDays;
		this.basePriceMmk = basePriceMmk;
	}
	
	public void softDelete() {
		if (this.active) {
	        this.active = false;
	        this.deletedAt = Instant.now();
	    }
	}
}
