package ru.classroom.dto.classroom;

public record ClassroomMemberResponse(
        String memberId,
        String userId,
        String username,
        String lastName,
        String firstName,
        String middleName
) {

}
