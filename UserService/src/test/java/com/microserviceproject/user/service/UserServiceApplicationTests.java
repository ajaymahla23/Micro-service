package com.microserviceproject.user.service;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import com.microserviceproject.user.service.externalservice.RatingService;
import com.microserviceproject.user.service.externalservice.dto.RatingReq;

@SpringBootTest
class UserServiceApplicationTests {
//	@Autowired
//	private RatingService ratingService;
	

	@Test
	void contextLoads() {
	}
	
//	@Test
//	void crateRating() {
//		RatingReq rating=RatingReq.builder().feedback("this is feifn clent request with springbooot")
//				.hotelId("9ae0e7f7-5945-4053-8e11-1b3789e49cf7").rating(10).userId("5c5ecb39-cd4e-4361-bf57-6ed0d2f16090")
//				.build();
//		ratingService.creteRating(rating);
//		System.out.println("create rating succesfully");
//	}

}
