package ru.classroom.dto.classroom;

public record DetailedClassroomResponse(
        String memberId,
        String name,
        String description,
        Long colorId,
        String colorHexCode,
        String textHexCode,
        String inviteCode,
        String permissions,
        String lastName,
        String firstName,
        String middleName,
        String username,
        boolean favorite,
        boolean hidden,
        boolean archived
) {

}
