package com.devprep.service;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.devprep.auth.JwtProvider;
import com.devprep.dto.LoginRequest;
import com.devprep.dto.SignupRequest;
import com.devprep.entity.Roll;
import com.devprep.entity.User;
import com.devprep.repository.UserRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class AuthService {

	private final JwtProvider jwtProvider;
	private final UserRepository userRepository;
	private final PasswordEncoder passwordEncoder;
	
	public void signup(SignupRequest req) {
		
		String passwordPattern =
	            "^(?=.*[a-z])(?=.*[A-Z])(?=.*\\d)(?=.*[!@#$%^&*()_+\\-=\\[\\]{};':\"\\\\|,.<>/?]).{8,}$";
		
		if (userRepository.findByUserId(req.getUserId()).isPresent()) {
			throw new IllegalArgumentException("이미 존재하는 아이디입니다.");
		}
		
		if (!req.getPassword().matches(passwordPattern)) {
	        throw new IllegalArgumentException(
	                "비밀번호는 영문 대문자, 소문자, 숫자, 특수문자를 포함하여 8자 이상이어야 합니다."
	        );
	    }
		
		if (!req.getPassword().equals(req.getConfirmPassword())) {
			throw new IllegalArgumentException("비밀번호가 일치하지 않습니다.");
		}
		
		if (userRepository.findByEmail(req.getEmail()).isPresent()) {
			throw new IllegalArgumentException("이미 존재하는 이메일입니다.");
		}
		
		User user = User.builder()
				.userId(req.getUserId())
				.password(passwordEncoder.encode(req.getPassword()))
				.name(req.getName())
				.nickname(req.getNickname())
				.email(req.getEmail())
				.role(Roll.USER)
				.build();
		
		userRepository.save(user);
	}
	
	public String login(LoginRequest req) {
		
		User user = userRepository.findByUserId(req.getUserId())
				.orElseThrow(() -> new IllegalArgumentException("사용자가 존재하지 않습니다."));
		
		if (!passwordEncoder.matches(req.getPassword(), user.getPassword())) {
			throw new IllegalArgumentException("아이디 또는 비밀번호가 올바르지 않습니다.");
		}
		
		return jwtProvider.createToken(user.getUserId());
	}
}
