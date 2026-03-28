package com.microservice.hotelservice.controller;

import java.util.Arrays;
import java.util.List;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;


@RestController
@RequestMapping("/api/staffs")
public class StaffController {
	
	@GetMapping()
	public List<String> staffs(){
		List<String> list=Arrays.asList("abc","def");
		return list;
	}

}
