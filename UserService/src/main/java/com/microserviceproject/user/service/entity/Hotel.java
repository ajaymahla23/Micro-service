package com.microserviceproject.user.service.entity;

import java.time.LocalDateTime;

public record Hotel(
		 String id,String name, String location,String about,LocalDateTime createdAt, LocalDateTime updatedAt
		 
		
		
		) {

}
