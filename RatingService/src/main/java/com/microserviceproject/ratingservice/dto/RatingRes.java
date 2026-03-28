package com.microserviceproject.ratingservice.dto;

import java.time.LocalDateTime;

public record RatingRes(
		
		 String ratingId,String userId,
		 String hotelId, String feedback,int rating, LocalDateTime createdAt,LocalDateTime updatedAt
		
		
		) {

}
