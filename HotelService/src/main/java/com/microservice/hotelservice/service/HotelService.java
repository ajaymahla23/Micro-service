package com.microservice.hotelservice.service;

import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;

import com.microservice.hotelservice.dto.HotelReq;
import com.microservice.hotelservice.dto.HotelRes;
import com.microservice.hotelservice.exception.ResourceNotFoundException;
import com.microservice.hotelservice.model.Hotel;
import com.microservice.hotelservice.reposiory.HotelRepo;

import lombok.extern.slf4j.Slf4j;

@Service
@Slf4j
public class HotelService {
	private final HotelRepo hotelRepo;
	public HotelService(HotelRepo hotelRepo) {
		this.hotelRepo=hotelRepo;
	}
	

//	@CacheEvict जब भी आप कोई नया Hotel save करें या update करें, तो hotels नाम के पूरे cache को clear कर दें।
	@CacheEvict(value = "hotels", allEntries = true)
	public HotelRes create(HotelReq req) {
		Hotel h=new Hotel();
		h.setAbout(req.about());
		h.setLocation(req.location());
		h.setName(req.name());
		hotelRepo.save(h);
		return new HotelRes(h.getId(), h.getName(),h.getLocation(), h.getAbout(), h.getCreatedAt(),h.getUpdatedAt());
	}
	

	@Cacheable(value = "hotels")
	public Page<Hotel> getAllHotet(int page, int size) {
		log.info("Fetching from DATABASE for page: {}", page);
		return hotelRepo.findAll(PageRequest.of(page, size));
	}

	public HotelRes getById(String hotelId) {
		Hotel h= hotelRepo.findById(hotelId).orElseThrow(()->new ResourceNotFoundException("hotel id not found"));
		return new HotelRes(h.getId(), h.getName(), h.getLocation(), h.getAbout(), h.getCreatedAt(), h.getUpdatedAt());
	}

	@CacheEvict(value = "hotels",allEntries = true)
	public HotelRes update(HotelReq req, String hotelId) {
		Hotel h= hotelRepo.findById(hotelId).orElseThrow(()->new ResourceNotFoundException("hotel id not found"));
		h.setAbout(req.about());
		h.setLocation(req.location());
		h.setName(req.name());
		hotelRepo.save(h);
		return new HotelRes(h.getId(), h.getName(), h.getLocation(), h.getAbout(), h.getCreatedAt(), h.getUpdatedAt());
	}

	public void deleteById(String hotelId) {
		if (!hotelRepo.existsById(hotelId)) {
		throw new IllegalArgumentException("hotel id not found");
	}
		hotelRepo.deleteById(hotelId);
	}

}
