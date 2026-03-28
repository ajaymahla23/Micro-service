package com.microserviceproject.user.service.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record UserReq( 
		@NotBlank(message = "Email empty nahi ho sakta")
@Email(message = "Valid email daalo")
String email,

@NotBlank(message = "Name required hai")
@Size(min = 2, max = 20, message = "Name 2 se 20 characters ka hona chahiye")
String name,

@Size(max = 500, message = "About max 500 characters ka ho sakta hai")
String about,
String password) {
}
