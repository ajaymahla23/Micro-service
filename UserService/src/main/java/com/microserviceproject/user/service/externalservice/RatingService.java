package com.microserviceproject.user.service.externalservice;

import java.util.List;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import com.microserviceproject.user.service.entity.Rating;
import com.microserviceproject.user.service.externalservice.dto.RatingReq;

@FeignClient(name="RATINGSERVICE")
public interface RatingService {
	
	@PostMapping("/api/rating")
	public ResponseEntity<?> creteRating(RatingReq req);
	
	@GetMapping("/api/rating/users/{userId}")
	public List<Rating> getRatingByUser(@PathVariable("userId")String userId);
	
	@GetMapping("/api/rating/ratingByUserAndHotel")
	public List<Rating> getRatingByHotelIdAndUserId(@RequestParam(name="userId")String userId,
			@RequestParam(name="hotelId")String hotelId);

}
