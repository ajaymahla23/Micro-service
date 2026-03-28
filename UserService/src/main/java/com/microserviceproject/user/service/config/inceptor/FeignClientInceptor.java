package com.microserviceproject.user.service.config.inceptor;

import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import feign.RequestInterceptor;
import feign.RequestTemplate;
import jakarta.servlet.http.HttpServletRequest;

@Component
public class FeignClientInceptor implements RequestInterceptor {

	@Override
	public void apply(RequestTemplate template) {
		ServletRequestAttributes requestAttributes =(ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
		if (requestAttributes !=null) {
			HttpServletRequest request=requestAttributes.getRequest();
			String authorizationHeader = request.getHeader("Authorization");
			if (authorizationHeader !=null) {
				template.header("Authorization", authorizationHeader);
			}
		}
		
	}

}
