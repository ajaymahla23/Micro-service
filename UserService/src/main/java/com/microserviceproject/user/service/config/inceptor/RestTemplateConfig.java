package com.microserviceproject.user.service.config.inceptor;

import org.springframework.cloud.client.loadbalancer.LoadBalanced;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpHeaders;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.context.annotation.RequestScope;

import jakarta.servlet.http.HttpServletRequest;

@Configuration
public class RestTemplateConfig {
	
	@Bean
	@LoadBalanced // Agar aap Eureka use kar rahe hain toh ye zaroori hai
	@RequestScope
	public RestTemplate restTemplate(HttpServletRequest request) {
		 RestTemplate restTemplate = new RestTemplate();
	String token=request.getHeader(HttpHeaders.AUTHORIZATION);
	if (token != null && !token.isEmpty()) {
        restTemplate.getInterceptors().add((outRequest, body, execution) -> {
            outRequest.getHeaders().set(HttpHeaders.AUTHORIZATION, token);
            return execution.execute(outRequest, body);
        });
    }
		return restTemplate;
		
	}

}
