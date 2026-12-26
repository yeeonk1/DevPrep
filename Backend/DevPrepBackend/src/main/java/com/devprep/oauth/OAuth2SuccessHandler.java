package com.devprep.oauth;

import java.io.IOException;

import org.springframework.security.core.Authentication;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.security.web.authentication.AuthenticationSuccessHandler;
import org.springframework.stereotype.Component;

import com.devprep.auth.JwtProvider;
import com.devprep.entity.Provider;
import com.devprep.entity.User;
import com.devprep.repository.UserRepository;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;

@Component
@RequiredArgsConstructor
public class OAuth2SuccessHandler implements AuthenticationSuccessHandler {

	private final JwtProvider jwtProvider;
	private final UserRepository userRepository;
	
	@Override
	public void onAuthenticationSuccess(HttpServletRequest request, HttpServletResponse response,
			Authentication authentication) throws IOException, ServletException {
		
		OAuth2User oAuth2User = (OAuth2User) authentication.getPrincipal();
		
		String providerId = oAuth2User.getAttribute("sub");
		
		User user = userRepository
				.findByProviderAndProviderId(Provider.GOOGLE, providerId)
				.orElseThrow(() -> new IllegalStateException("사용자를 찾을 수 없습니다."));
		
		String accessToken = jwtProvider.createToken(user.getUserId());
		
		String redirectUrl = "http://localhost:5173/oauth2/callback#accessToken=" + accessToken;
		
		response.sendRedirect(redirectUrl);
	}
}
