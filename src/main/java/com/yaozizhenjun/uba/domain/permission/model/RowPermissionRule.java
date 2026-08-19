package com.yaozizhenjun.uba.domain.permission.model;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

public class RowPermissionRule {

    public static final String DENY_ALL_VALUE = "__ROW_PERMISSION_DENY_ALL__";

    private final Long id;
    private final String resourceId;
    private String ruleName;
    private String ruleDescription;
    private final Set<AuthorizedSubject> subjects = new LinkedHashSet<AuthorizedSubject>();
    private final List<RowFilterExpression> filterExpressions = new ArrayList<RowFilterExpression>();
    private RuleStatus status;
    private final LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    private RowPermissionRule(Long id,
                              String resourceId,
                              String ruleName,
                              String ruleDescription,
                              Set<AuthorizedSubject> subjects,
                              List<RowFilterExpression> filterExpressions,
                              RuleStatus status,
                              LocalDateTime createdAt,
                              LocalDateTime updatedAt) {
        this.id = id;
        this.resourceId = requireText(resourceId, "Resource ID is required");
        this.createdAt = createdAt == null ? LocalDateTime.now() : createdAt;
        update(ruleName, ruleDescription, subjects, filterExpressions, status);
        this.updatedAt = updatedAt == null ? this.createdAt : updatedAt;
    }

    public static RowPermissionRule create(String resourceId,
                                           String ruleName,
                                           String ruleDescription,
                                           Set<AuthorizedSubject> subjects,
                                           List<RowFilterExpression> filterExpressions,
                                           RuleStatus status) {
        LocalDateTime now = LocalDateTime.now();
        return new RowPermissionRule(null, resourceId, ruleName, ruleDescription,
                subjects, filterExpressions, status, now, now);
    }

    public static RowPermissionRule reconstitute(Long id,
                                                 String resourceId,
                                                 String ruleName,
                                                 String ruleDescription,
                                                 Set<AuthorizedSubject> subjects,
                                                 List<RowFilterExpression> filterExpressions,
                                                 RuleStatus status,
                                                 LocalDateTime createdAt,
                                                 LocalDateTime updatedAt) {
        return new RowPermissionRule(id, resourceId, ruleName, ruleDescription,
                subjects, filterExpressions, status, createdAt, updatedAt);
    }

    public void update(String ruleName,
                       String ruleDescription,
                       Set<AuthorizedSubject> subjects,
                       List<RowFilterExpression> filterExpressions,
                       RuleStatus status) {
        if (subjects == null || subjects.isEmpty()) {
            throw new IllegalArgumentException("Authorized subjects are required");
        }
        if (filterExpressions == null || filterExpressions.isEmpty()) {
            throw new IllegalArgumentException("Row filters are required");
        }
        this.ruleName = requireText(ruleName, "Rule name is required");
        this.ruleDescription = ruleDescription;
        this.subjects.clear();
        this.subjects.addAll(subjects);
        this.filterExpressions.clear();
        this.filterExpressions.addAll(filterExpressions);
        this.status = status == null ? RuleStatus.ENABLED : status;
        this.updatedAt = LocalDateTime.now();
    }

    public boolean appliesTo(UserPermissionContext userContext) {
        if (!RuleStatus.ENABLED.equals(status)) {
            return false;
        }
        for (AuthorizedSubject subject : subjects) {
            if (subject.matches(userContext)) {
                return true;
            }
        }
        return false;
    }

    public List<ResolvedRowFilter> resolveFilters(UserPermissionContext userContext) {
        List<ResolvedRowFilter> resolved = new ArrayList<ResolvedRowFilter>();
        for (RowFilterExpression expression : filterExpressions) {
            resolved.add(expression.resolve(userContext, DENY_ALL_VALUE));
        }
        return resolved;
    }

    public void changeStatus(RuleStatus status) {
        this.status = status == null ? RuleStatus.ENABLED : status;
        this.updatedAt = LocalDateTime.now();
    }

    public Long getId() {
        return id;
    }

    public String getResourceId() {
        return resourceId;
    }

    public String getRuleName() {
        return ruleName;
    }

    public String getRuleDescription() {
        return ruleDescription;
    }

    public Set<AuthorizedSubject> getSubjects() {
        return Collections.unmodifiableSet(subjects);
    }

    public List<RowFilterExpression> getFilterExpressions() {
        return Collections.unmodifiableList(filterExpressions);
    }

    public RuleStatus getStatus() {
        return status;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    private static String requireText(String value, String message) {
        if (value == null || value.trim().isEmpty()) {
            throw new IllegalArgumentException(message);
        }
        return value;
    }
}
