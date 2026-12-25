package com.devprep.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.devprep.dto.LoginRequest;
import com.devprep.dto.LoginResponse;
import com.devprep.dto.SignupRequest;
import com.devprep.service.AuthService;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
public class AuthController {
	
	private final AuthService authService;

	@PostMapping("/signup")
	public ResponseEntity<String> signup(
			@RequestBody SignupRequest req) {
		
		authService.signup(req);
		
		return ResponseEntity.ok("회원가입이 완료되었습니다.");
	}
	
	@PostMapping("/login")
	public ResponseEntity<LoginResponse> login(@RequestBody LoginRequest req) {
		String accessToken = authService.login(req);
		
		return ResponseEntity.ok(new LoginResponse(accessToken));
	}
}
