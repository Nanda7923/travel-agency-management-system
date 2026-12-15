package com.tms.entity;

import java.math.BigDecimal;
import java.time.Instant;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "destinations")
public class Destination extends BaseEntity {
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;
	
	@Column(nullable = false, length = 150)
	private String name;
	
	@Column(length = 100)
	private String region;
	
	@Column(nullable = false, length = 100)
	private String country;
	
	@Column(nullable = false, columnDefinition = "TEXT")
	private String description;
	
	@Column(nullable = false, precision = 9, scale = 6)
	private BigDecimal latitude;
	
	@Column(nullable = false, precision = 9, scale = 6)
	private BigDecimal longitude;
	
	@Column(name = "is_active", nullable = false)
	private boolean active = true;
	
	@Column(name = "deleted_at")
	private Instant deletedAt;
	
	protected Destination() {}
	
	public  Destination(String name, String region, String country, String description, BigDecimal latitude, BigDecimal longitude) {
		this.name = name;
	    this.region = region;
	    this.country = country;
	    this.description = description;
	    this.latitude = latitude;
	    this.longitude = longitude;
	}
	
	public Long getId() {
		return id;
	}

	public String getName() {
		return name;
	}

	public void setName(String name) {
		this.name = name;
	}

	public String getRegion() {
		return region;
	}

	public void setRegion(String region) {
		this.region = region;
	}

	public String getCountry() {
		return country;
	}

	public void setCountry(String country) {
		this.country = country;
	}

	public String getDescription() {
		return description;
	}

	public void setDescription(String description) {
		this.description = description;
	}

	public BigDecimal getLatitude() {
		return latitude;
	}

	public void setLatitude(BigDecimal latitude) {
		this.latitude = latitude;
	}

	public BigDecimal getLongitude() {
		return longitude;
	}

	public void setLongitude(BigDecimal longitude) {
		this.longitude = longitude;
	}

	public Instant getDeletedAt() {
		return deletedAt;
	}

	public boolean isActive() {
		return active;
	}

	public void setActive(boolean active) {
		this.active = active;
	}

	public void setDeletedAt(Instant deletedAt) {
		this.deletedAt = deletedAt;
	}
	
	public void softDelete() {
		if (this.active) {
	        this.active = false;
	        this.deletedAt = Instant.now();
	    }
	}
	
}
