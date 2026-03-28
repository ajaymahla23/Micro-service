package com.microservice.hotelservice.dto;

public record RatingEvent(String ratingId,String userId,int rating,String feedback,String eventType) {

}
