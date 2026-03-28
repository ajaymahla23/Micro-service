package com.microserviceproject.ratingservice.controller;

import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.microserviceproject.ratingservice.dto.RatingReq;
import com.microserviceproject.ratingservice.dto.RatingRes;
import com.microserviceproject.ratingservice.entity.Rating;
import com.microserviceproject.ratingservice.service.RatingService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/rating")
public class RatingController {
	private final RatingService ratingService;
	
	public RatingController(RatingService ratingService) {
		this.ratingService=ratingService;
	}
	
	@PostMapping
	public ResponseEntity<RatingRes> create(@Valid @RequestBody RatingReq req){
		RatingRes res=ratingService.create(req);
		return ResponseEntity.status(HttpStatus.CREATED).body(res);
		
	}
	@GetMapping("/all")
	public ResponseEntity<Page<Rating>> ratingList(@RequestParam(name="page",defaultValue = "0")int page, 
			@RequestParam(name="size",defaultValue = "10")int size){
		return ResponseEntity.ok(ratingService.getAllRating(page,size));
		
	}
	
	@GetMapping("/users/{userId}")
	public ResponseEntity<List<RatingRes>> getRatingByUser(@PathVariable("userId")String userId){
		return ResponseEntity.ok(ratingService.findByUserId(userId));
		
	}
	
	@GetMapping("/ratingByUserAndHotel")
	public ResponseEntity<List<RatingRes>> ratingListByUserAndHotel(@RequestParam(name="userId")String userId,
			@RequestParam(name="hotelId")String hotelId){
		return ResponseEntity.ok(ratingService.findByUserIdAndHotelId(userId,hotelId));
		
	}
	
	@GetMapping("/{ratingId}")
	public ResponseEntity<RatingRes> ratingList(@PathVariable("ratingId")String ratingId){
		return ResponseEntity.ok(ratingService.findById(ratingId));
		
	}
	
	@PutMapping("/{ratingId}")
	public ResponseEntity<RatingRes> update(@Valid @RequestBody RatingReq req,@PathVariable("ratingId")String ratingId){
		RatingRes res=ratingService.update(req,ratingId);
		return ResponseEntity.status(HttpStatus.CREATED).body(res);
		
	}

	@DeleteMapping("/{ratingId}")
	public ResponseEntity<Void> delete(@PathVariable("ratingId")String ratingId){
		ratingService.delete(ratingId);
		return ResponseEntity.noContent().build();
		
	}
}
