package com.microservice.hotelservice.reposiory;

import org.springframework.data.jpa.repository.JpaRepository;

import com.microservice.hotelservice.model.Hotel;

public interface HotelRepo extends JpaRepository<Hotel, String> {

}
