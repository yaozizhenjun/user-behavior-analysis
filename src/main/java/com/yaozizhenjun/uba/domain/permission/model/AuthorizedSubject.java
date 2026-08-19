package com.yaozizhenjun.uba.domain.permission.model;

import java.util.Objects;

public class AuthorizedSubject {

    private final SubjectType subjectType;
    private final String subjectId;
    private final String subjectName;

    public AuthorizedSubject(SubjectType subjectType, String subjectId, String subjectName) {
        this.subjectType = requireNonNull(subjectType, "Subject type is required");
        this.subjectId = requireText(subjectId, "Subject ID is required");
        this.subjectName = subjectName;
    }

    public boolean matches(UserPermissionContext userContext) {
        if (SubjectType.USER_ACCOUNT.equals(subjectType)) {
            return subjectId.equals(userContext.getUserId());
        }
        return userContext.getDepartmentIds().contains(subjectId);
    }

    public SubjectType getSubjectType() {
        return subjectType;
    }

    public String getSubjectId() {
        return subjectId;
    }

    public String getSubjectName() {
        return subjectName;
    }

    @Override
    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }
        if (!(other instanceof AuthorizedSubject)) {
            return false;
        }
        AuthorizedSubject that = (AuthorizedSubject) other;
        return subjectType == that.subjectType && Objects.equals(subjectId, that.subjectId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(subjectType, subjectId);
    }

    private static String requireText(String value, String message) {
        if (value == null || value.trim().isEmpty()) {
            throw new IllegalArgumentException(message);
        }
        return value;
    }

    private static <T> T requireNonNull(T value, String message) {
        if (value == null) {
            throw new IllegalArgumentException(message);
        }
        return value;
    }
}
