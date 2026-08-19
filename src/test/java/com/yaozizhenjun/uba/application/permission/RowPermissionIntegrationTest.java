package com.yaozizhenjun.uba.application.permission;

import com.yaozizhenjun.uba.application.permission.dto.RowPermissionDtos;
import com.yaozizhenjun.uba.application.service.AnalysisQueryApplicationService;
import com.yaozizhenjun.uba.application.service.AnalysisQueryResult;
import com.yaozizhenjun.uba.domain.acceleration.model.AccelerationContext;
import com.yaozizhenjun.uba.domain.acceleration.model.EngineCapability;
import com.yaozizhenjun.uba.domain.acceleration.model.EngineType;
import com.yaozizhenjun.uba.domain.acceleration.model.FreshnessRequirement;
import com.yaozizhenjun.uba.domain.analysis.model.AnalysisConfig;
import com.yaozizhenjun.uba.domain.analysis.model.FilterTree;
import com.yaozizhenjun.uba.domain.analysis.model.MetricAggregation;
import com.yaozizhenjun.uba.domain.analysis.model.MetricSpec;
import com.yaozizhenjun.uba.domain.analysis.model.ResourceRef;
import com.yaozizhenjun.uba.domain.analysis.model.TimeGranularity;
import com.yaozizhenjun.uba.domain.analysis.model.TimeRange;
import com.yaozizhenjun.uba.domain.permission.model.FilterOperator;
import com.yaozizhenjun.uba.domain.permission.model.FilterValueType;
import com.yaozizhenjun.uba.domain.permission.model.ResourceType;
import com.yaozizhenjun.uba.domain.permission.model.RowPermissionDecision;
import com.yaozizhenjun.uba.domain.permission.model.RowPermissionRule;
import com.yaozizhenjun.uba.domain.permission.model.SubjectType;
import com.yaozizhenjun.uba.domain.permission.model.UserPermissionContext;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.Arrays;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@Transactional
class RowPermissionIntegrationTest {

    @Autowired
    private RowPermissionAdminApplicationService adminService;

    @Autowired
    private RowPermissionDecisionApplicationService decisionService;

    @Autowired
    private AnalysisQueryApplicationService analysisQueryService;

    @Test
    void appliesAllMatchedRulesAndIncludesPermissionInQueryCacheKey() {
        createResource("EV_PERMISSION_001");
        createRule("EV_PERMISSION_001", departmentSubject("D001", "Beijing Branch"),
                "city", FilterOperator.IN, FilterValueType.USER_ATTRIBUTE, "cityCodes");
        createRule("EV_PERMISSION_001", userSubject("U001", "Operator"),
                "channel", FilterOperator.EQ, FilterValueType.LITERAL, "APP");

        UserPermissionContext userContext = userContext(
                "U001",
                Collections.singletonList("D001"),
                "cityCodes",
                Arrays.asList("110000", "120000")
        );

        RowPermissionDecision decision = decisionService.decide("EV_PERMISSION_001", userContext);
        assertThat(decision.getMatchedRuleIds()).hasSize(2);
        assertThat(decision.getFilters()).hasSize(2);
        assertThat(decision.getPolicyVersion()).isEqualTo(2L);

        AnalysisQueryResult result = analysisQueryService.query(
                analysisConfig("EV_PERMISSION_001"),
                accelerationContext("U001", false),
                userContext
        );

        assertThat(result.getSql()).contains("city IN ('110000', '120000')");
        assertThat(result.getSql()).contains("channel = 'APP'");
        assertThat(result.getCacheKey()).contains(":permission:" + decision.getFingerprint());
    }

    @Test
    void deniesMatchedUserWhenRequiredAttributeIsMissing() {
        createResource("EV_PERMISSION_002");
        createRule("EV_PERMISSION_002", departmentSubject("D002", "Shanghai Branch"),
                "city", FilterOperator.IN, FilterValueType.USER_ATTRIBUTE, "cityCodes");

        UserPermissionContext userContext = new UserPermissionContext(
                "U002",
                "Tester",
                Collections.singletonList("D002"),
                Collections.<String, List<String>>emptyMap()
        );

        RowPermissionDecision decision = decisionService.decide("EV_PERMISSION_002", userContext);

        assertThat(decision.isMatched()).isTrue();
        assertThat(decision.getFilters().get(0).getValues())
                .containsExactly(RowPermissionRule.DENY_ALL_VALUE);
    }

    @Test
    void preRunDoesNotGenerateResultCacheKey() {
        AnalysisQueryResult result = analysisQueryService.query(
                analysisConfig("EV_WITHOUT_PERMISSION"),
                accelerationContext("U003", true),
                new UserPermissionContext(
                        "U003", null, Collections.<String>emptyList(),
                        Collections.<String, List<String>>emptyMap())
        );

        assertThat(result.getCacheKey()).isNull();
    }

    private void createResource(String resourceId) {
        RowPermissionDtos.ResourceCreateRequest request = new RowPermissionDtos.ResourceCreateRequest();
        request.resourceId = resourceId;
        request.resourceName = "Test event";
        request.resourceType = ResourceType.EVENT;
        adminService.createResource(request);
    }

    private void createRule(String resourceId,
                            RowPermissionDtos.AuthorizedSubjectDto subject,
                            String field,
                            FilterOperator operator,
                            FilterValueType rightType,
                            String rightValue) {
        RowPermissionDtos.RuleCreateRequest request = new RowPermissionDtos.RuleCreateRequest();
        request.ruleName = "Rule for " + field;
        request.subjects = Collections.singletonList(subject);
        RowPermissionDtos.FilterConditionDto filter = new RowPermissionDtos.FilterConditionDto();
        filter.fieldName = field;
        filter.operator = operator;
        filter.rightType = rightType;
        filter.rightValue = rightValue;
        request.filterConditions = Collections.singletonList(filter);
        adminService.createRule(resourceId, request);
    }

    private RowPermissionDtos.AuthorizedSubjectDto departmentSubject(String id, String name) {
        return subject(SubjectType.DEPARTMENT, id, name);
    }

    private RowPermissionDtos.AuthorizedSubjectDto userSubject(String id, String name) {
        return subject(SubjectType.USER_ACCOUNT, id, name);
    }

    private RowPermissionDtos.AuthorizedSubjectDto subject(SubjectType type, String id, String name) {
        RowPermissionDtos.AuthorizedSubjectDto subject = new RowPermissionDtos.AuthorizedSubjectDto();
        subject.subjectType = type;
        subject.subjectId = id;
        subject.subjectName = name;
        return subject;
    }

    private UserPermissionContext userContext(String userId,
                                              List<String> departmentIds,
                                              String attributeName,
                                              List<String> attributeValues) {
        Map<String, List<String>> attributes = new LinkedHashMap<String, List<String>>();
        attributes.put(attributeName, attributeValues);
        return new UserPermissionContext(userId, "Tester", departmentIds, attributes);
    }

    private AnalysisConfig analysisConfig(String resourceId) {
        return new AnalysisConfig(
                new ResourceRef(resourceId, "EVENT", "event_table"),
                new TimeRange(LocalDate.of(2026, 8, 1), LocalDate.of(2026, 8, 7)),
                TimeGranularity.DAY,
                Collections.emptyList(),
                Collections.singletonList(new MetricSpec(null, "pv", MetricAggregation.COUNT, null)),
                FilterTree.empty()
        );
    }

    private AccelerationContext accelerationContext(String userId, boolean preRun) {
        return new AccelerationContext(
                EngineType.STARROCKS,
                "default",
                userId,
                preRun,
                EngineCapability.starRocksDefault(),
                FreshnessRequirement.realtime()
        );
    }
}
