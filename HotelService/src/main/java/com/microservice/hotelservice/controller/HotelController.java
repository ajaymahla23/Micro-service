package com.microservice.hotelservice.controller;

import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.microservice.hotelservice.dto.HotelReq;
import com.microservice.hotelservice.dto.HotelRes;
import com.microservice.hotelservice.model.Hotel;
import com.microservice.hotelservice.service.HotelService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/hotel")
public class HotelController {
	private final HotelService hotelService;
	public HotelController(HotelService hotelService) {
		this.hotelService=hotelService;
	}
	
	@PostMapping
	public ResponseEntity<?> create(@Valid @RequestBody HotelReq req){
		HotelRes res=hotelService.create(req);
		return ResponseEntity.status(HttpStatus.CREATED).body(res);
	}
	
	@GetMapping("/all")
	public ResponseEntity<Page<Hotel>> allHotels(@RequestParam(name="page",defaultValue="0")int page,
			@RequestParam(name="size",defaultValue="10")int size){
		return ResponseEntity.ok(hotelService.getAllHotet(page,size));
	}
	
	@GetMapping("/{hotelId}")
	public ResponseEntity<HotelRes> hotelDeatil(@PathVariable("hotelId")String hotelId){
		return ResponseEntity.ok(hotelService.getById(hotelId));
	}
	
	@PutMapping("/{hotelId}")
	public ResponseEntity<HotelRes> update(@Valid @RequestBody HotelReq req, @PathVariable("hotelId")String hotelId){
		return ResponseEntity.ok(hotelService.update(req,hotelId));
	}
	
	@DeleteMapping("/{hotelId}")
	public ResponseEntity<Void> delete(@PathVariable("hotelId")String hotelId){
		hotelService.deleteById(hotelId);
		return ResponseEntity.noContent().build();
	}

}
