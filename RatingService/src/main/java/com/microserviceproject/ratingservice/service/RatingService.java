package com.microserviceproject.ratingservice.service;

import java.lang.ProcessHandle.Info;
import java.util.ArrayList;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.microserviceproject.ratingservice.dto.RatingReq;
import com.microserviceproject.ratingservice.dto.RatingRes;
import com.microserviceproject.ratingservice.entity.Rating;
import com.microserviceproject.ratingservice.repository.RatingRepo;

import lombok.extern.slf4j.Slf4j;

@Service
@Transactional
@Slf4j
public class RatingService {
	@Autowired
	private KafkaProducerService kafkaProducerService;
	
private final RatingRepo ratingRepo;
	
	public RatingService(RatingRepo ratingRepo) {
		this.ratingRepo=ratingRepo;
	}

	public RatingRes create(RatingReq req) {
		Rating r=new Rating();
		r.setFeedback(req.feedback());
		r.setRating(req.rating());
		r.setHotelId(req.hotelId());
		r.setUserId(req.userId());
		ratingRepo.save(r);		
		kafkaProducerService.sendRatingEvent(r);
		return new RatingRes(r.getRatingId(),r.getUserId(), r.getHotelId(), r.getFeedback(), r.getRating(), r.getCreatedAt(), r.getUpdatedAt());
	}

	@Cacheable(value = "ratings")
	public Page<Rating> getAllRating(int page, int size) {
		log.info("rating list {} : ",size);
		return ratingRepo.findAll(PageRequest.of(page, size));
	}

	public RatingRes findById(String ratingId) {
		Rating r=ratingRepo.findById(ratingId).orElseThrow();
		return new RatingRes(r.getRatingId(),r.getUserId(), r.getHotelId(), r.getFeedback(), r.getRating(), r.getCreatedAt(), r.getUpdatedAt());
	}

	public RatingRes update( RatingReq req, String ratingId) {
		Rating r=ratingRepo.findById(ratingId).orElseThrow();
		r.setFeedback(req.feedback());
		r.setRating(req.rating());
		ratingRepo.save(r);
		return new RatingRes(r.getRatingId(),r.getUserId(), r.getHotelId(), r.getFeedback(), r.getRating(), r.getCreatedAt(), r.getUpdatedAt());
	}

	public void delete(String ratingId) {
		if (!ratingRepo.existsById(ratingId)) {
			throw new IllegalArgumentException("id not found");
		}
		ratingRepo.deleteById(ratingId);
		
	}

	public List<RatingRes> findByUserId(String userId) {
		List<Rating> ratigList=ratingRepo.findAllByUserId(userId);
		List<RatingRes> list=new ArrayList<>();
		for (Rating r : ratigList) {
			RatingRes res=new RatingRes(r.getRatingId(), r.getUserId(), r.getHotelId(), r.getFeedback(), r.getRating(), r.getCreatedAt(), r.getUpdatedAt());
			list.add(res);
		}
		return list;
	}

	public List<RatingRes> findByUserIdAndHotelId(String userId, String hotelId) {
		List<Rating> ratigList=ratingRepo.findAllByUserIdAndHotelId(userId,hotelId);
		List<RatingRes> list=new ArrayList<>();
		for (Rating r : ratigList) {
			RatingRes res=new RatingRes(r.getRatingId(), r.getUserId(), r.getHotelId(), r.getFeedback(), r.getRating(), r.getCreatedAt(), r.getUpdatedAt());
			list.add(res);
		}
		return list;
	}

}
