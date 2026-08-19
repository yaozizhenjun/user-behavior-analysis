package com.yaozizhenjun.uba.application.permission.dto;

import com.yaozizhenjun.uba.domain.permission.model.FilterOperator;
import com.yaozizhenjun.uba.domain.permission.model.FilterValueType;
import com.yaozizhenjun.uba.domain.permission.model.ResourceType;
import com.yaozizhenjun.uba.domain.permission.model.RuleStatus;
import com.yaozizhenjun.uba.domain.permission.model.SubjectType;

import javax.validation.Valid;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public final class RowPermissionDtos {

    private RowPermissionDtos() {
    }

    public static class ResourceCreateRequest {
        @NotBlank
        public String resourceId;
        @NotBlank
        public String resourceName;
        @NotNull
        public ResourceType resourceType;
    }

    public static class ResourceView {
        public Long id;
        public String resourceId;
        public String resourceName;
        public ResourceType resourceType;
        public int ruleCount;
        public boolean enabled;
        public long policyVersion;
    }

    public static class RuleCreateRequest {
        @NotBlank
        public String ruleName;
        public String ruleDescription;
        @Valid
        @NotEmpty
        public List<AuthorizedSubjectDto> subjects = new ArrayList<AuthorizedSubjectDto>();
        @Valid
        @NotEmpty
        public List<FilterConditionDto> filterConditions = new ArrayList<FilterConditionDto>();
        public RuleStatus status = RuleStatus.ENABLED;
    }

    public static class RuleUpdateRequest extends RuleCreateRequest {
    }

    public static class RuleView {
        public Long id;
        public String resourceId;
        public String ruleName;
        public String ruleDescription;
        public List<AuthorizedSubjectDto> subjects = new ArrayList<AuthorizedSubjectDto>();
        public List<FilterConditionDto> filterConditions = new ArrayList<FilterConditionDto>();
        public RuleStatus status;
    }

    public static class AuthorizedSubjectDto {
        @NotNull
        public SubjectType subjectType;
        @NotBlank
        public String subjectId;
        public String subjectName;
    }

    public static class FilterConditionDto {
        @NotBlank
        public String fieldName;
        public String fieldLabel;
        @NotNull
        public FilterOperator operator;
        @NotNull
        public FilterValueType rightType;
        @NotBlank
        public String rightValue;
        public String rightLabel;
    }

    public static class UserContextDto {
        @NotBlank
        public String userId;
        public String userName;
        public List<String> departmentIds = new ArrayList<String>();
        public Map<String, List<String>> attributes = new LinkedHashMap<String, List<String>>();
    }

    public static class DecisionRequest {
        @NotBlank
        public String resourceId;
        @Valid
        @NotNull
        public UserContextDto user;
    }

    public static class ResolvedFilterView {
        public String fieldName;
        public FilterOperator operator;
        public List<String> values = new ArrayList<String>();
        public String source = "ROW_PERMISSION";
    }

    public static class DecisionResponse {
        public String resourceId;
        public String userId;
        public boolean matched;
        public List<Long> matchedRuleIds = new ArrayList<Long>();
        public List<ResolvedFilterView> filters = new ArrayList<ResolvedFilterView>();
        public long policyVersion;
        public String fingerprint;
    }

    public static Map<String, List<String>> emptyAttributes() {
        return Collections.emptyMap();
    }
}
