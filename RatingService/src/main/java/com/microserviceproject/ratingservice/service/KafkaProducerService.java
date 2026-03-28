package com.microserviceproject.ratingservice.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

import com.microserviceproject.ratingservice.dto.RatingEvent;
import com.microserviceproject.ratingservice.entity.Rating;

@Service
public class KafkaProducerService {
	
	@Autowired
	private KafkaTemplate<String, RatingEvent> kafkaTemplate;

	public void sendRatingEvent(Rating r) {
		RatingEvent event=new RatingEvent(r.getRatingId(),r.getUserId(), r.getRating(), r.getFeedback(),"RATING_NOTIFICATION");
		kafkaTemplate.send("rating-topic",event);
	}

}
