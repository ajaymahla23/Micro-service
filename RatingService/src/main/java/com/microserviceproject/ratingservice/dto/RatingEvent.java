package com.microserviceproject.ratingservice.dto;

public record RatingEvent(String ratingId,String userId,int rating,String feedback,String eventType) {

}
