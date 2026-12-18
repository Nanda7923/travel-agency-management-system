package com.tms.exception;

public class ResourceNotFoundException extends RuntimeException {
	private static final long serialVersionUID = 1L;
	
	public ResourceNotFoundException(String message) {
		super(message);
	}

	public static ResourceNotFoundException of(String resourceName, Long id) {
	      return new ResourceNotFoundException(
	                resourceName + " not found with id: " + id
	      );
	}
}
