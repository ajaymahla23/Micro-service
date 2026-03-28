package com.microserviceproject.user.service.dto;

import java.time.LocalDateTime;
import java.util.List;

import com.microserviceproject.user.service.entity.Rating;

public record HotelRes(String id,String name,String location,String about,LocalDateTime createdAt, LocalDateTime updatedAt,List<Rating> ratingList) {

}
