package ru.classroom.dto.classroom;

import ru.classroom.constant.RoleCode;

import java.util.List;
import java.util.Map;

public record DetailedClassroomMembersResponse(Map<RoleCode, List<ClassroomMemberResponse>> members) {

}
