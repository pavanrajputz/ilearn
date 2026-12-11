package in.devigo.ilearn.dto;

import lombok.*;

import java.time.LocalDateTime;

public record ClassroomResponse(
        Long id,
        String name,
        String description,
        String subject,
        String classCode,
        LocalDateTime createdAt
) { }
