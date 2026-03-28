package com.microserviceproject.user.service.externalservice;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

import com.microserviceproject.user.service.entity.Hotel;

@FeignClient(name="HOTELSERVICE")
public interface HotelService {
	
//	declarative method
	@GetMapping("/api/hotel/{hotelId}")
	public Hotel getHotels(@PathVariable("hotelId") String hotelId);
	
	@GetMapping("/api/hotel/{hotelId}")
	public Hotel getRatingByHotels(@PathVariable("hotelId") String hotelId);

}
