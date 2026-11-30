package ru.classroom.dto.user;

import java.time.OffsetDateTime;

public record CurrentUserResponse(
        String id,
        String username,
        String email,
        String lastName,
        String firstName,
        String middleName,
        String accountStatusName,
        OffsetDateTime createdAt
) {

}
