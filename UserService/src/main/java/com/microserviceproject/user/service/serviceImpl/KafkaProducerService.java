package com.microserviceproject.user.service.serviceImpl;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

import com.microserviceproject.user.service.entity.User;
import com.microserviceproject.user.service.event.UserEvent;

@Service
public class KafkaProducerService {
	
	@Autowired
	private KafkaTemplate<String, UserEvent>  kafkaTemplate;

	public void sendUserEvent(User savedUser) {
		UserEvent event=new UserEvent();
		event.setUserId(savedUser.getId());
		event.setEmail(savedUser.getEmail());
		event.setEventType("USER_CREATED");
		kafkaTemplate.send("user-topic", event);
		
	}

}
