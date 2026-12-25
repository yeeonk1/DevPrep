package com.devprep.auth;

import java.util.Date;

import org.springframework.stereotype.Component;

import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;

@Component
public class JwtProvider {

	private final String secretKey = "devprep-secret-key-12345678901234567890";
	
	public String createToken(String userId) {
		return Jwts.builder()
				.subject(userId)
				.issuedAt(new Date())
				.expiration(new Date(System.currentTimeMillis() + 1000 * 60 * 60))
				.signWith(Keys.hmacShaKeyFor(secretKey.getBytes()))
				.compact();
	}
	
	public boolean validateToken(String token) {
		
		try {
			Jwts.parser()
				.verifyWith(Keys.hmacShaKeyFor(secretKey.getBytes()))
				.build()
				.parseSignedClaims(token);
			
			return true;
			
		} catch (Exception e) {
			return false;
		}
	}
	
	public String getUserId(String token) {
		
		return Jwts.parser()
				.verifyWith(Keys.hmacShaKeyFor(secretKey.getBytes()))
				.build()
				.parseSignedClaims(token)
				.getPayload()
				.getSubject();
	}
}
