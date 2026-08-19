package com.yaozizhenjun.uba.infrastructure.permission.persistence;

import com.yaozizhenjun.uba.domain.permission.model.AuthorizedSubject;
import com.yaozizhenjun.uba.domain.permission.model.SubjectType;

import javax.persistence.Column;
import javax.persistence.Embeddable;
import javax.persistence.EnumType;
import javax.persistence.Enumerated;
import java.util.Objects;

@Embeddable
public class RowPermissionSubjectJpaEmbeddable {

    @Enumerated(EnumType.STRING)
    @Column(name = "subject_type", nullable = false, length = 32)
    private SubjectType subjectType;

    @Column(name = "subject_value", nullable = false, length = 128)
    private String subjectId;

    @Column(name = "subject_name", length = 128)
    private String subjectName;

    protected RowPermissionSubjectJpaEmbeddable() {
    }

    RowPermissionSubjectJpaEmbeddable(AuthorizedSubject subject) {
        this.subjectType = subject.getSubjectType();
        this.subjectId = subject.getSubjectId();
        this.subjectName = subject.getSubjectName();
    }

    AuthorizedSubject toDomain() {
        return new AuthorizedSubject(subjectType, subjectId, subjectName);
    }

    @Override
    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }
        if (!(other instanceof RowPermissionSubjectJpaEmbeddable)) {
            return false;
        }
        RowPermissionSubjectJpaEmbeddable that = (RowPermissionSubjectJpaEmbeddable) other;
        return subjectType == that.subjectType && Objects.equals(subjectId, that.subjectId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(subjectType, subjectId);
    }
}
