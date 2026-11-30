package ru.classroom.dto.auth;

public record LocalLoginResult(
        String userId,
        LocalLoginUserResponse localLoginUserResponse
) {

}
