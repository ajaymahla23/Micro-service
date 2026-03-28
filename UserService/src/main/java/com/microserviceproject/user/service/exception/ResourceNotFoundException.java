package com.microserviceproject.user.service.exception;

public class ResourceNotFoundException extends RuntimeException  {
	
	public ResourceNotFoundException(String message) {
		super(message);
	}

}
