package com.microserviceproject.ratingservice.config;

import javax.crypto.spec.SecretKeySpec;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.NimbusJwtDecoder;
import org.springframework.security.web.SecurityFilterChain;

import io.jsonwebtoken.io.Decoders;

@Configuration
@EnableMethodSecurity
public class RatingSecurityConfig {
	@Value("${jwt.secret}")
    private String secret;
	
	@Bean
	public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
		return http.csrf(csrf->csrf.disable())
				.authorizeHttpRequests(auth->auth.anyRequest().authenticated())
				.oauth2ResourceServer(oauth->oauth.jwt(Customizer.withDefaults()))
				.sessionManagement(session->session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
				.build();
	}
	
	@Bean
	public JwtDecoder  jwtDecoder() {
		 byte[] keyBytes = Decoders.BASE64.decode(secret);
		    SecretKeySpec originalKey = new SecretKeySpec(keyBytes, "HmacSHA256");		    
		    return NimbusJwtDecoder.withSecretKey(originalKey).build();
	}

}
