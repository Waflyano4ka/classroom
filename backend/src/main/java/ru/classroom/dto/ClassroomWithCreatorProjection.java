package ru.classroom.dto;

import ru.classroom.entity.ClassroomMembership;
import ru.classroom.entity.User;

public record ClassroomWithCreatorProjection(
        ClassroomMembership membership,
        User creator
) {

}
