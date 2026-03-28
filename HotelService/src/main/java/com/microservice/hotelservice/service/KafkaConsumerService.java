package com.microservice.hotelservice.service;

import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;

import com.microservice.hotelservice.dto.RatingEvent;
import com.microservice.hotelservice.dto.UserEvent;

@Service
public class KafkaConsumerService {
	
	@KafkaListener(topics = "user-topic",groupId = "microservice-group")
	public void consume(UserEvent event) {
		 System.out.println("Received Event: " + event);
	}
	
	@KafkaListener(topics="rating-topic",groupId = "microservice-group")
	public void ratingConsume(RatingEvent event) {
		System.out.println("Received Event: " + event);
	}

}
