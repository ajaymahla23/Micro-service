package com.microserviceproject.user.service.controller;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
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

import com.microserviceproject.user.service.dto.UserReq;
import com.microserviceproject.user.service.dto.UserResponse;
import com.microserviceproject.user.service.entity.User;
import com.microserviceproject.user.service.externalservice.RatingService;
import com.microserviceproject.user.service.externalservice.dto.RatingReq;
import com.microserviceproject.user.service.serviceImpl.UserService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/user")
public class UserController {
	@Autowired
	private UserService userService;
	@Autowired
	private RatingService ratingService;
	
	Logger logger=LoggerFactory.getLogger(UserController.class);
		
	
	@GetMapping("/all")
	public ResponseEntity<Page<User>> allUser(@RequestParam(name = "page",defaultValue = "0") int page,
			@RequestParam(name = "size",defaultValue = "10") int size) {		
		return ResponseEntity.ok(userService.fetchAllUser(page, size));		
	}
	
	
	@GetMapping("/{userId}")	
	public ResponseEntity<UserResponse> userDetail(@PathVariable("userId") String userId) {		
			return ResponseEntity.ok(userService.findById(userId));	
	}
	
	@DeleteMapping("/{userId}")
	public ResponseEntity<Void> deleteUser(@PathVariable("userId") String userId) {
		 userService.deleteUser(userId);
		return ResponseEntity.noContent().build();
	}
	
	@PutMapping("/{userId}")
	public ResponseEntity<?> updateUser(@Valid @RequestBody UserReq req,@PathVariable("userId") String userId) {
		return ResponseEntity.ok(userService.updateUser(req,userId));
	}	
	

//	RATING
	@PostMapping("/create-rating")
	public ResponseEntity<?> createRating(@RequestBody RatingReq req) {
		return ResponseEntity.status(HttpStatus.CREATED).body(ratingService.creteRating(req));
	}
	
	@GetMapping("/getRatingByHotelAndUser")
	public ResponseEntity<?>  getRatingByHotelAndUser(@RequestParam(name="userId")String userId,
			@RequestParam(name="hotelId")String hotelId) {
		return ResponseEntity.ok(userService.getRatingByHotelAndUser(userId,hotelId));
		
	}
	
	
}
