package com.microserviceproject.user.service.externalservice.dto;

import lombok.Builder;

@Builder
public record RatingReq(String feedback,int rating,String userId,String hotelId) {

}
