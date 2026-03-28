package com.microserviceproject.user.service.serviceImpl;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.CachePut;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.client.RestTemplate;

import com.microserviceproject.user.service.dto.AuthReq;
import com.microserviceproject.user.service.dto.AuthResponse;
import com.microserviceproject.user.service.dto.HotelRes;
import com.microserviceproject.user.service.dto.UserReq;
import com.microserviceproject.user.service.dto.UserResponse;
import com.microserviceproject.user.service.entity.Hotel;
import com.microserviceproject.user.service.entity.Rating;
import com.microserviceproject.user.service.entity.User;
import com.microserviceproject.user.service.event.UserEvent;
import com.microserviceproject.user.service.exception.ResourceNotFoundException;
import com.microserviceproject.user.service.externalservice.HotelService;
import com.microserviceproject.user.service.externalservice.RatingService;
import com.microserviceproject.user.service.externalservice.dto.RatingReq;
import com.microserviceproject.user.service.repository.UserRepo;
import com.microserviceproject.user.service.util.JwtService;

import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import io.github.resilience4j.ratelimiter.annotation.RateLimiter;
import io.github.resilience4j.retry.annotation.Retry;
import jakarta.servlet.http.HttpServletRequest;

@Service
//ACID Property
//@Transactional ka matlab:
//Is class (ya method) ke andar jitne bhi database operations honge,woh ek single transaction me execute honge.
//without transactioal
//Pehla save successful,Dusra save fail
//To kya hoga?
//❌ Half data save ho jayega
//❌ Database inconsistent ho jayega
@Transactional
public class UserService {
	@Autowired
	private UserRepo userRepo;
	@Autowired
	private RestTemplate restTemplate;
	@Autowired
	private HotelService hotelService;
	@Autowired
	private AuthenticationManager authenticationManager;
	@Autowired
	private JwtService jwtService;
	@Autowired
	private RatingService ratingService;
	@Autowired
	private KafkaProducerService kafkaProducerService;
	
	Logger logger=LoggerFactory.getLogger(UserService.class);

	@CacheEvict(allEntries = true,value = "users")
	public User save(UserReq req) {
		boolean existEmail= userRepo.existsByEmail(req.email());
		if (existEmail) {
			throw new IllegalArgumentException("Email already exist");
		}
		User u=new User();
		u.setAbout(req.about());
		u.setEmail(req.email());
		u.setName(req.name());
		u.setPassword(req.password());
//		user.setPassword(passwordEncoder.encode(req.password()));
		User savedUser=userRepo.save(u);
		kafkaProducerService.sendUserEvent(savedUser);
		return savedUser;
	}

//	allEntries = true → pura cache clear karega
//key = "#userId" → sirf ek specific entry clear karega
//beforeInvocation = false 👉 Cache tab clear hoga jab method successfully complete ho.
	@CacheEvict(value = "users", key="#userId", beforeInvocation = false)
	public void deleteUser(String userId) {		
		if (!userRepo.existsById(userId)) {
			throw new ResourceNotFoundException("User not found with id: "+userId);
		}
		userRepo.deleteById(userId);
	}
	
//	❓ CachePut vs CacheEvict?
//			CachePut → Update cache
//			CacheEvict → Remove cache

	@CachePut(value = "users", key="#userId")
	public UserResponse updateUser(UserReq req, String userId) {
		User u=userRepo.findById(userId).orElseThrow(()->new ResourceNotFoundException("User not found with id: "+userId));
		if (!u.getEmail().equals(req.email()) && userRepo.existsByEmail(req.email())) {
			throw new IllegalArgumentException("Email already used");
		}
		u.setAbout(req.about());
		u.setEmail(req.email());
		u.setName(req.name());
		UserResponse r=new UserResponse(u.getId(), u.getEmail(),u.getName(), u.getAbout(),u.getCreatedAt(),u.getUpdatedAt(),null);
		return r;
	}


//	Ye Microservices orchestration pattern ka example hai.
//	public UserResponse findById(String userId) {
//		User u=userRepo.findById(userId).orElseThrow(()->new ResourceNotFoundException("User not found with id: "+userId));
////	    ArrayList<Rating> ratingByUser=restTemplate.getForObject("http://localhost:8083/api/rating/users/"+u.getId(), ArrayList.class);
////		Rating[] ratingsArray =restTemplate.getForObject("http://localhost:8083/api/rating/users/"+u.getId(), Rating[].class);	
////		USE RESTEMPLATE CONCEPT 
//		Rating[] ratingsArray =restTemplate.getForObject("http://RATINGSERVICE/api/rating/users/"+u.getId(), Rating[].class);
//		List<Rating> ratinglist=	Arrays.stream(ratingsArray ).toList();
//		logger.info("Rating list: {}", ratinglist);
//	for (Rating rating : ratinglist) {
//		String hotelid=rating.getHotelId();
////		ResponseEntity<Hotel> hotel=restTemplate.getForEntity("http://localhost:8082/api/hotel/"+hotelid, Hotel.class);
////		ResponseEntity<Hotel> hotel=restTemplate.getForEntity("http://HOTELSERVICE/api/hotel/"+hotelid, Hotel.class);
////		 rating.setHotel(hotel.getBody());
////		USE FEIGN CLIENT CONCEPT
//		rating.setHotel(hotelService.getHotels(hotelid));
//	}
//		return new UserResponse(u.getId(), u.getEmail(),u.getName(), u.getAbout(),u.getCreatedAt(),u.getUpdatedAt(),ratinglist);
//	}
	
	int retryCounter=1;
	
	@CircuitBreaker(name="ratingHotelBreaker",fallbackMethod = "fallbackUser")
	@Retry(name="ratingHotelService")
	@RateLimiter(name="ratingHotelLimiter")
	@Cacheable(value = "users")
	public UserResponse findById(String userId) {
		logger.info("retry counter {} ",retryCounter);
		retryCounter++;
		User u=userRepo.findById(userId).orElseThrow(()->new ResourceNotFoundException("User not found with id: "+userId));
		List<Rating> ratinglist =ratingService.getRatingByUser(u.getId());
		logger.info("Rating list: {}", ratinglist);
	for (Rating rating : ratinglist) {
		rating.setHotel(hotelService.getHotels(rating.getHotelId()));
	}
		return new UserResponse(u.getId(), u.getEmail(),u.getName(), u.getAbout(),u.getCreatedAt(),u.getUpdatedAt(),ratinglist);
	}
	
	
	public UserResponse fallbackUser(String userId, Exception ex) {
	    logger.error("External service failure: {}", ex.getMessage());
	    User u = userRepo.findById(userId)
	            .orElseThrow(() -> new ResourceNotFoundException("User not found"));
	    return new UserResponse(
	            u.getId(),
	            u.getEmail(),
	            u.getName(),
	            u.getAbout(),
	            u.getCreatedAt(),
	            u.getUpdatedAt(),
	            Collections.emptyList() // No ratings
	    );
	}
	
//	public ResponseEntity<UserResponse> ratingHotelFallback(String userId,Exception e){
//		logger.info("if service down {} :",e.getMessage());
//		UserResponse response=UserResponse.builder().email("dummy@gmail.com").name("dummy")
//				.about("this is dummy data with circuit breker bcoz any service down").build();
//		 return ResponseEntity.ok(response);
//		
//	}

	@Cacheable(value = "hotelRatingCache", key = "{#userId, #hotelId}")
	public HotelRes getRatingByHotelAndUser(String userId, String hotelId) {
		Hotel h= hotelService.getRatingByHotels(hotelId);
		List<Rating> ratingList=ratingService.getRatingByHotelIdAndUserId(userId,hotelId);
		logger.info("Hotel {} : ",h);
		logger.info("hotelRatingCache {} : ",ratingList);
		return new HotelRes(h.id(), h.about(), h.name(), h.location(), h.createdAt(), h.updatedAt(), ratingList);
	}

	public Object login(AuthReq request) {
		 User user = userRepo.findByEmail(request.username()).orElseThrow(()->new ResourceNotFoundException("user not found"));
//		 Authentication authentication = authenticationManager.authenticate(
//		            new UsernamePasswordAuthenticationToken(
//		                    request.username(),
//		                    request.password()
//		            )
//		    );
//	        if (user == null || !passwordEncoder.matches(request.password(), user.getPassword())) {
//	            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Invalid Credentials");
//	        }
//		 User user = userRepo.findByEmail(request.username()).get();
	        String token = jwtService.generateToken(user);
	        System.out.println("token = "+token);
		return token;
	}

	@Cacheable(value = "users")
	public Page<User> fetchAllUser(int page, int size) {
		logger.info("user list {} : ",page);
		return userRepo.findAll(PageRequest.of(page, size));
	}

}
