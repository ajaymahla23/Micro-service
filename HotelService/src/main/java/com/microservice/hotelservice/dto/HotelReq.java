package com.microservice.hotelservice.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record HotelReq(
		@NotBlank(message="name required")
		@Size(min=2)
		String name,
		@NotBlank(message="location requird")
		String location,
		String about) {

}
