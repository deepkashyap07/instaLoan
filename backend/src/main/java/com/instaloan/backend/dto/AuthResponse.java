package com.instaloan.backend.dto;

import com.instaloan.backend.entity.Role;

public record AuthResponse(
		String token,
		String userId,
		String name,
		String email,
		Role role) {
}
