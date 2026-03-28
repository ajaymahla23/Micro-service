package com.microserviceproject.user.service.dto;

import java.time.LocalDateTime;
import java.util.List;

import com.microserviceproject.user.service.entity.Rating;

import lombok.Builder;

@Builder
public record UserResponse(
		 String id, String email,String name,String about,LocalDateTime createdAt,LocalDateTime updatedAt,List<Rating> ratings		
		) {
}
