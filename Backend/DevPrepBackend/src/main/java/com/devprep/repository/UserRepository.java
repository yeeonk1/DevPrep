package com.devprep.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.devprep.entity.Provider;
import com.devprep.entity.User;

public interface UserRepository extends JpaRepository<User, Long> {

	Optional<User> findByUserId(String userId);
	Optional<User> findByEmail(String email);
	Optional<User> findByProviderAndProviderId(Provider provider, String providerId);
}
