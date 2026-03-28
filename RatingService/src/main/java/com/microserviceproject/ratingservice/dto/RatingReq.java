package com.microserviceproject.ratingservice.dto;

public record RatingReq( 
		String feedback,
		 int rating,
		 String userId,
		 String hotelId
		) {

}
