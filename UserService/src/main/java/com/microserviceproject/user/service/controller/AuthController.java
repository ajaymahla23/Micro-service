package com.microserviceproject.user.service.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.microserviceproject.user.service.dto.AuthReq;
import com.microserviceproject.user.service.dto.UserReq;
import com.microserviceproject.user.service.serviceImpl.UserService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/auth")
public class AuthController {
	@Autowired
	private UserService userService;
	
	
	 @PostMapping("/login")
	    public ResponseEntity<?> login(@RequestBody AuthReq request) {
	        return ResponseEntity.ok(userService.login(request));
	    }
	 
	 @PostMapping("/register")
		public ResponseEntity<?> registerUser(@Valid @RequestBody UserReq req) {
			return ResponseEntity.status(HttpStatus.CREATED).body(userService.save(req));
		}


}
