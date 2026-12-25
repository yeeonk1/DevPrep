package com.devprep.dto;

import lombok.Data;

@Data
public class SignupRequest {

	private String userId;
	private String password;
	private String name;
	private String nickname;
	private String email;
	
}
