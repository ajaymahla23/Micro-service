package com.microserviceproject.ratingservice.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.microserviceproject.ratingservice.entity.Rating;

public interface RatingRepo extends JpaRepository<Rating, String>{

	List<Rating> findAllByUserId(String userId);

	List<Rating> findAllByUserIdAndHotelId(String userId, String hotelId);

}
