package ru.classroom.dto.classroom;

public record ClassroomColorResponse(
        long id,
        String code,
        String name,
        String hexCode,
        String textHexCode
) {

}
