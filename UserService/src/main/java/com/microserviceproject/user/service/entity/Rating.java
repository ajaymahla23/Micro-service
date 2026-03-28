package com.microserviceproject.user.service.entity;

import java.time.LocalDateTime;

import lombok.Getter;
import lombok.Setter;

@Setter
@Getter
public class Rating {
	
	private String ratingId;
	private String userId;
	private String hotelId;
	private String feedback;
	private int rating;
	private LocalDateTime createdAt;
	private LocalDateTime updatedAt;
	private Hotel hotel;

}
