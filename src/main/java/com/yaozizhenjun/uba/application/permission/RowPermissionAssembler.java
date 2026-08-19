package com.yaozizhenjun.uba.application.permission;

import com.yaozizhenjun.uba.application.permission.dto.RowPermissionDtos;
import com.yaozizhenjun.uba.domain.permission.model.AuthorizedSubject;
import com.yaozizhenjun.uba.domain.permission.model.ResolvedRowFilter;
import com.yaozizhenjun.uba.domain.permission.model.RowFilterExpression;
import com.yaozizhenjun.uba.domain.permission.model.RowPermissionDecision;
import com.yaozizhenjun.uba.domain.permission.model.RowPermissionResource;
import com.yaozizhenjun.uba.domain.permission.model.RowPermissionRule;
import com.yaozizhenjun.uba.domain.permission.model.UserPermissionContext;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

final class RowPermissionAssembler {

    private RowPermissionAssembler() {
    }

    static RowPermissionDtos.ResourceView toResourceView(RowPermissionResource resource) {
        RowPermissionDtos.ResourceView view = new RowPermissionDtos.ResourceView();
        view.id = resource.getId();
        view.resourceId = resource.getResourceId();
        view.resourceName = resource.getResourceName();
        view.resourceType = resource.getResourceType();
        view.ruleCount = resource.getRuleCount();
        view.enabled = resource.isEnabled();
        view.policyVersion = resource.getPolicyVersion();
        return view;
    }

    static RowPermissionDtos.RuleView toRuleView(RowPermissionRule rule) {
        RowPermissionDtos.RuleView view = new RowPermissionDtos.RuleView();
        view.id = rule.getId();
        view.resourceId = rule.getResourceId();
        view.ruleName = rule.getRuleName();
        view.ruleDescription = rule.getRuleDescription();
        view.status = rule.getStatus();
        for (AuthorizedSubject subject : rule.getSubjects()) {
            RowPermissionDtos.AuthorizedSubjectDto dto = new RowPermissionDtos.AuthorizedSubjectDto();
            dto.subjectType = subject.getSubjectType();
            dto.subjectId = subject.getSubjectId();
            dto.subjectName = subject.getSubjectName();
            view.subjects.add(dto);
        }
        for (RowFilterExpression expression : rule.getFilterExpressions()) {
            RowPermissionDtos.FilterConditionDto dto = new RowPermissionDtos.FilterConditionDto();
            dto.fieldName = expression.getFieldName();
            dto.fieldLabel = expression.getFieldLabel();
            dto.operator = expression.getOperator();
            dto.rightType = expression.getRightType();
            dto.rightValue = expression.getRightValue();
            dto.rightLabel = expression.getRightLabel();
            view.filterConditions.add(dto);
        }
        return view;
    }

    static Set<AuthorizedSubject> toSubjects(List<RowPermissionDtos.AuthorizedSubjectDto> dtos) {
        Set<AuthorizedSubject> subjects = new LinkedHashSet<AuthorizedSubject>();
        if (dtos == null) {
            return subjects;
        }
        for (RowPermissionDtos.AuthorizedSubjectDto dto : dtos) {
            subjects.add(new AuthorizedSubject(dto.subjectType, dto.subjectId, dto.subjectName));
        }
        return subjects;
    }

    static List<RowFilterExpression> toFilterExpressions(List<RowPermissionDtos.FilterConditionDto> dtos) {
        List<RowFilterExpression> expressions = new ArrayList<RowFilterExpression>();
        if (dtos == null) {
            return expressions;
        }
        for (RowPermissionDtos.FilterConditionDto dto : dtos) {
            expressions.add(new RowFilterExpression(
                    dto.fieldName,
                    dto.fieldLabel,
                    dto.operator,
                    dto.rightType,
                    dto.rightValue,
                    dto.rightLabel
            ));
        }
        return expressions;
    }

    static UserPermissionContext toUserContext(RowPermissionDtos.UserContextDto dto) {
        return new UserPermissionContext(dto.userId, dto.userName, dto.departmentIds, dto.attributes);
    }

    static RowPermissionDtos.DecisionResponse toDecisionResponse(RowPermissionDecision decision,
                                                                 UserPermissionContext userContext) {
        RowPermissionDtos.DecisionResponse response = new RowPermissionDtos.DecisionResponse();
        response.resourceId = decision.getResourceId();
        response.userId = userContext.getUserId();
        response.matched = decision.isMatched();
        response.matchedRuleIds.addAll(decision.getMatchedRuleIds());
        response.policyVersion = decision.getPolicyVersion();
        response.fingerprint = decision.getFingerprint();
        for (ResolvedRowFilter filter : decision.getFilters()) {
            RowPermissionDtos.ResolvedFilterView view = new RowPermissionDtos.ResolvedFilterView();
            view.fieldName = filter.getFieldName();
            view.operator = filter.getOperator();
            view.values.addAll(filter.getValues());
            response.filters.add(view);
        }
        return response;
    }
}
