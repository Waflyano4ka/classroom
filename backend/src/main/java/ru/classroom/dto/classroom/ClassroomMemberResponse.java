package ru.classroom.dto.classroom;

public class ClassroomMemberResponse {

    private final String memberId;
    private final String userId;
    private final String username;
    private final String lastName;
    private final String firstName;
    private final String middleName;

    public ClassroomMemberResponse(String memberId, String userId, String username, String lastName, String firstName, String middleName) {
        this.memberId = memberId;
        this.userId = userId;
        this.username = username;
        this.lastName = lastName;
        this.firstName = firstName;
        this.middleName = middleName;
    }

    public String getMemberId() {
        return memberId;
    }

    public String getUserId() {
        return userId;
    }

    public String getUsername() {
        return username;
    }

    public String getLastName() {
        return lastName;
    }

    public String getFirstName() {
        return firstName;
    }

    public String getMiddleName() {
        return middleName;
    }
}
