package com.microserviceproject.user.service.util;

import java.security.Key;
import java.util.Date;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import com.microserviceproject.user.service.entity.User;

import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;

@Service
public class JwtService {
//	private final String SECERET_KEY="bXlzZWNyZXRrZXlteXNlY3JldGtleW15c2VjcmV0a2V5";
	@Value("${jwt.secret}")
    private String secret;



	public String generateToken(User user) {
        return Jwts.builder()
                .setSubject(user.getEmail())
//                .claim("roles", user.getEmail())
                .setIssuedAt(new Date())
                .setExpiration(new Date(System.currentTimeMillis() + 1000 * 60 * 59))
                .signWith(getSignKey(), SignatureAlgorithm.HS256)
                .compact();
    }

	private Key getSignKey() {
		 return 
//				 Keys.secretKeyFor(SignatureAlgorithm.HS256);
				 Keys.hmacShaKeyFor(Decoders.BASE64.decode(secret));
	}

}
