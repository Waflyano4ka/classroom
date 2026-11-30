package ru.classroom.dto.classroom;

import ru.classroom.constant.RoleCode;

import java.util.List;
import java.util.Map;

public class DetailedClassroomMembersResponse {

    private final Map<RoleCode, List<ClassroomMemberResponse>> members;

    public DetailedClassroomMembersResponse(
            Map<RoleCode, List<ClassroomMemberResponse>> members
    ) {
        this.members = members;
    }

    public Map<RoleCode, List<ClassroomMemberResponse>> getMembers() {
        return members;
    }
}
