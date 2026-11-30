package ru.classroom.dto.classroom;

public record ClassroomCardResponse(
        String memberId,
        String classId,
        String name,
        String colorHexCode,
        String textHexCode,
        String permissions,
        String lastName,
        String firstName,
        String middleName,
        String username,
        boolean favorite,
        boolean hidden,
        boolean archived) {

}
