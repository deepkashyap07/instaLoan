package com.instaloan.backend.service;

import java.time.Instant;

import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.instaloan.backend.dto.AuthResponse;
import com.instaloan.backend.dto.LoginRequest;
import com.instaloan.backend.dto.RegisterRequest;
import com.instaloan.backend.entity.Role;
import com.instaloan.backend.entity.User;
import com.instaloan.backend.repository.UserRepository;
import com.instaloan.backend.security.JwtService;
import com.instaloan.backend.security.UserPrincipal;

@Service
public class AuthService {

	private final UserRepository userRepository;
	private final PasswordEncoder passwordEncoder;
	private final AuthenticationManager authenticationManager;
	private final JwtService jwtService;

	public AuthService(
			UserRepository userRepository,
			PasswordEncoder passwordEncoder,
			AuthenticationManager authenticationManager,
			JwtService jwtService) {
		this.userRepository = userRepository;
		this.passwordEncoder = passwordEncoder;
		this.authenticationManager = authenticationManager;
		this.jwtService = jwtService;
	}

	public AuthResponse register(RegisterRequest request) {
		if (userRepository.existsByEmail(request.email())) {
			throw new IllegalArgumentException("Email is already registered");
		}

		User user = User.builder()
				.name(request.name())
				.email(request.email())
				.password(passwordEncoder.encode(request.password()))
				.role(Role.USER)
				.createdAt(Instant.now())
				.build();

		User savedUser = userRepository.save(user);
		String token = jwtService.generateToken(new UserPrincipal(savedUser));

		return toAuthResponse(savedUser, token);
	}

	public AuthResponse login(LoginRequest request) {
		authenticationManager.authenticate(
				new UsernamePasswordAuthenticationToken(request.email(), request.password()));

		User user = userRepository.findByEmail(request.email())
				.orElseThrow(() -> new IllegalArgumentException("Invalid email or password"));
		String token = jwtService.generateToken(new UserPrincipal(user));

		return toAuthResponse(user, token);
	}

	private AuthResponse toAuthResponse(User user, String token) {
		return new AuthResponse(
				token,
				user.getId(),
				user.getName(),
				user.getEmail(),
				user.getRole());
	}
}
