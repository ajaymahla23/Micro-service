package com.apigateway.config;

import java.util.Base64;

import javax.crypto.spec.SecretKeySpec;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.reactive.EnableWebFluxSecurity;
import org.springframework.security.config.web.server.ServerHttpSecurity;
import org.springframework.security.oauth2.jwt.NimbusReactiveJwtDecoder;
import org.springframework.security.oauth2.jwt.ReactiveJwtDecoder;
import org.springframework.security.web.server.SecurityWebFilterChain;

@Configuration
@EnableWebFluxSecurity
public class SecurityConfig {
	
	@Value("${jwt.secret}")
    private String secretkey;
	
	@Bean
	public SecurityWebFilterChain securityWebFilterChain(ServerHttpSecurity security) {
		return security.csrf(ServerHttpSecurity.CsrfSpec::disable)
				.authorizeExchange(auth->auth.pathMatchers("/auth/**").permitAll()
						.anyExchange().authenticated())
//				Gateway JWT validate karega.
				.oauth2ResourceServer(oauth->oauth.jwt(Customizer.withDefaults()))
				.build();		
	}
	
	 @Bean
	    public ReactiveJwtDecoder jwtDecoder() {
	        byte[] keyBytes = Base64.getDecoder().decode(secretkey);
	        SecretKeySpec key = new SecretKeySpec(keyBytes, "HmacSHA256");
	        return NimbusReactiveJwtDecoder.withSecretKey(key).build();
	    }

}
