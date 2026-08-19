package com.yaozizhenjun.uba.infrastructure.permission.persistence;

import com.yaozizhenjun.uba.domain.permission.model.AuthorizedSubject;
import com.yaozizhenjun.uba.domain.permission.model.RowFilterExpression;
import com.yaozizhenjun.uba.domain.permission.model.RowPermissionRule;
import com.yaozizhenjun.uba.domain.permission.model.RuleStatus;

import javax.persistence.CollectionTable;
import javax.persistence.Column;
import javax.persistence.ElementCollection;
import javax.persistence.Entity;
import javax.persistence.EnumType;
import javax.persistence.Enumerated;
import javax.persistence.FetchType;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.OrderColumn;
import javax.persistence.Table;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

@Entity
@Table(name = "row_permission_rule")
public class RowPermissionRuleJpaEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "resource_id", nullable = false, length = 64)
    private String resourceId;

    @Column(name = "rule_name", nullable = false, length = 128)
    private String ruleName;

    @Column(name = "rule_description", length = 512)
    private String ruleDescription;

    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name = "row_permission_rule_subject", joinColumns = @JoinColumn(name = "rule_id"))
    private Set<RowPermissionSubjectJpaEmbeddable> subjects =
            new LinkedHashSet<RowPermissionSubjectJpaEmbeddable>();

    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name = "row_permission_rule_filter", joinColumns = @JoinColumn(name = "rule_id"))
    @OrderColumn(name = "sort_order")
    private List<RowPermissionFilterJpaEmbeddable> filters =
            new ArrayList<RowPermissionFilterJpaEmbeddable>();

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 32)
    private RuleStatus status;

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;

    protected RowPermissionRuleJpaEntity() {
    }

    static RowPermissionRuleJpaEntity fromDomain(RowPermissionRule rule) {
        RowPermissionRuleJpaEntity entity = new RowPermissionRuleJpaEntity();
        entity.id = rule.getId();
        entity.updateFrom(rule);
        return entity;
    }

    void updateFrom(RowPermissionRule rule) {
        this.resourceId = rule.getResourceId();
        this.ruleName = rule.getRuleName();
        this.ruleDescription = rule.getRuleDescription();
        this.status = rule.getStatus();
        this.createdAt = rule.getCreatedAt();
        this.updatedAt = rule.getUpdatedAt();
        this.subjects.clear();
        for (AuthorizedSubject subject : rule.getSubjects()) {
            this.subjects.add(new RowPermissionSubjectJpaEmbeddable(subject));
        }
        this.filters.clear();
        for (RowFilterExpression filter : rule.getFilterExpressions()) {
            this.filters.add(new RowPermissionFilterJpaEmbeddable(filter));
        }
    }

    RowPermissionRule toDomain() {
        Set<AuthorizedSubject> domainSubjects = new LinkedHashSet<AuthorizedSubject>();
        for (RowPermissionSubjectJpaEmbeddable subject : subjects) {
            domainSubjects.add(subject.toDomain());
        }
        List<RowFilterExpression> domainFilters = new ArrayList<RowFilterExpression>();
        for (RowPermissionFilterJpaEmbeddable filter : filters) {
            domainFilters.add(filter.toDomain());
        }
        return RowPermissionRule.reconstitute(
                id, resourceId, ruleName, ruleDescription, domainSubjects,
                domainFilters, status, createdAt, updatedAt
        );
    }

    Long getId() {
        return id;
    }
}
