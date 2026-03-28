package com.microservice.hotelservice.dto;

import java.time.LocalDateTime;

public record HotelRes( String id,String name,String location,String about,LocalDateTime createdAt, LocalDateTime updatedAt) {

}
