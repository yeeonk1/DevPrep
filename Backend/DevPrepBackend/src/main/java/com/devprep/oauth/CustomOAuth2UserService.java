package com.devprep.oauth;

import java.util.UUID;

import org.springframework.security.oauth2.client.userinfo.DefaultOAuth2UserService;
import org.springframework.security.oauth2.client.userinfo.OAuth2UserRequest;
import org.springframework.security.oauth2.core.OAuth2AuthenticationException;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.stereotype.Service;

import com.devprep.entity.Provider;
import com.devprep.entity.Roll;
import com.devprep.entity.User;
import com.devprep.repository.UserRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class CustomOAuth2UserService extends DefaultOAuth2UserService {

	private final UserRepository userRepository;
	
	@Override
	public OAuth2User loadUser(OAuth2UserRequest userRequest) throws OAuth2AuthenticationException {
		
		OAuth2User oAuth2User = super.loadUser(userRequest);
		
		String providerId = oAuth2User.getAttribute("sub");
		String email = oAuth2User.getAttribute("email");
		String name = oAuth2User.getAttribute("name");
		
		User user = userRepository
				.findByProviderAndProviderId(Provider.GOOGLE, providerId)
                .orElseGet(() -> registerGoogleUser(
                        providerId, email, name
                ));
		
		return oAuth2User;
	}
	
	private User registerGoogleUser(String providerId, String email, String name) {
		
		if (userRepository.findByEmail(email).isPresent()) {
			throw new OAuth2AuthenticationException(
					new org.springframework.security.oauth2.core.OAuth2Error(
	                "email_already_registered"
			        ), "이미 가입된 이메일입니다. 기존 계정으로 로그인해 주세요.");
		}
		
		User user = User.builder()
				.userId("google_" + UUID.randomUUID())
				.password(null)
				.email(email)
				.name(name)
				.provider(Provider.GOOGLE)
				.providerId(providerId)
				.role(Roll.USER)
				.build();
		
		return userRepository.save(user);
	}
}
