package in.devigo.ilearn.dto;

import in.devigo.ilearn.enums.Role;

import java.time.Instant;

public record UserResponse(
        Long id,
        String name,
        String email,
        Role role,
        Instant createdAt
) { }
