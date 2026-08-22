package com.yaozizhenjun.uba.application.permission;

import com.yaozizhenjun.uba.application.permission.dto.RowPermissionDtos;
import com.yaozizhenjun.uba.application.port.UserPermissionContextProvider;
import com.yaozizhenjun.uba.application.service.AnalysisQueryApplicationService;
import com.yaozizhenjun.uba.application.service.AnalysisQueryResult;
import com.yaozizhenjun.uba.domain.acceleration.model.AccelerationContext;
import com.yaozizhenjun.uba.domain.acceleration.model.EngineCapability;
import com.yaozizhenjun.uba.domain.acceleration.model.EngineType;
import com.yaozizhenjun.uba.domain.acceleration.model.FreshnessRequirement;
import com.yaozizhenjun.uba.domain.analysis.model.AnalysisConfig;
import com.yaozizhenjun.uba.domain.analysis.model.FilterCondition;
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
import com.yaozizhenjun.uba.domain.permission.model.SubjectType;
import com.yaozizhenjun.uba.domain.permission.model.UserPermissionContext;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.Arrays;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;

@SpringBootTest
@Transactional
class RowPermissionIntegrationTest {

    @Autowired
    private RowPermissionAdminApplicationService adminService;

    @Autowired
    private RowPermissionDecisionApplicationService decisionService;

    @Autowired
    private AnalysisQueryApplicationService analysisQueryService;

    @MockBean
    private UserPermissionContextProvider userPermissionContextProvider;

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
        given(userPermissionContextProvider.resolve("U001")).willReturn(userContext);

        RowPermissionDecision decision = decisionService.decide("EV_PERMISSION_001", "U001");
        assertThat(decision.getMatchedRuleIds()).hasSize(2);
        assertThat(decision.getFilters()).hasSize(2);
        assertThat(decision.getPolicyVersion()).isEqualTo(2L);

        AnalysisQueryResult result = analysisQueryService.query(
                analysisConfig("EV_PERMISSION_001"),
                accelerationContext("U001", false)
        );

        assertThat(result.getSql()).contains("city IN ('110000', '120000')");
        assertThat(result.getSql()).contains("channel = 'APP'");
        assertThat(result.getCacheKey()).contains(":permission:" + decision.getFingerprint());
        verify(userPermissionContextProvider, times(2)).resolve("U001");
    }

    @Test
    void deniesMatchedUserWhenRequiredAttributeIsMissingForNegativeOperators() {
        createResource("EV_PERMISSION_002");
        createRule("EV_PERMISSION_002", departmentSubject("D002", "Shanghai Branch"),
                "city", FilterOperator.NE, FilterValueType.USER_ATTRIBUTE, "cityCodes");
        createRule("EV_PERMISSION_002", departmentSubject("D002", "Shanghai Branch"),
                "city", FilterOperator.NOT_IN, FilterValueType.USER_ATTRIBUTE, "cityCodes");

        UserPermissionContext userContext = new UserPermissionContext(
                "U002",
                "Tester",
                Collections.singletonList("D002"),
                Collections.<String, List<String>>emptyMap()
        );
        given(userPermissionContextProvider.resolve("U002")).willReturn(userContext);

        RowPermissionDecision decision = decisionService.decide("EV_PERMISSION_002", "U002");

        assertThat(decision.isMatched()).isTrue();
        assertThat(decision.getFilters()).allMatch(filter -> filter.isAlwaysFalse());

        AnalysisQueryResult result = analysisQueryService.query(
                analysisConfig("EV_PERMISSION_002"),
                accelerationContext("U002", false)
        );
        assertThat(result.getSql()).contains("1 = 0");
        assertThat(result.getSql()).doesNotContain("ROW_PERMISSION_DENY_ALL");
    }

    @Test
    void preservesOriginalOrGroupAndCombinesPermissionWithAnd() {
        createResource("EV_PERMISSION_003");
        createRule("EV_PERMISSION_003", userSubject("U004", "Analyst"),
                "channel", FilterOperator.EQ, FilterValueType.LITERAL, "APP");
        given(userPermissionContextProvider.resolve("U004")).willReturn(new UserPermissionContext(
                "U004", "Analyst", Collections.<String>emptyList(),
                Collections.<String, List<String>>emptyMap()));

        FilterTree originalFilters = new FilterTree("OR", Arrays.asList(
                new FilterCondition("country", "EQ", "CN"),
                new FilterCondition("country", "EQ", "SG")
        ));
        AnalysisQueryResult result = analysisQueryService.query(
                analysisConfig("EV_PERMISSION_003", originalFilters),
                accelerationContext("U004", false)
        );

        assertThat(result.getSql())
                .contains("((country = 'CN' OR country = 'SG') AND (channel = 'APP'))");
    }

    @Test
    void preRunDoesNotGenerateResultCacheKey() {
        AnalysisQueryResult result = analysisQueryService.query(
                analysisConfig("EV_WITHOUT_PERMISSION"),
                accelerationContext("U003", true)
        );

        assertThat(result.getCacheKey()).isNull();
        verifyNoInteractions(userPermissionContextProvider);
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
        return analysisConfig(resourceId, FilterTree.empty());
    }

    private AnalysisConfig analysisConfig(String resourceId, FilterTree filters) {
        return new AnalysisConfig(
                new ResourceRef(resourceId, "EVENT", "event_table"),
                new TimeRange(LocalDate.of(2026, 8, 1), LocalDate.of(2026, 8, 7)),
                TimeGranularity.DAY,
                Collections.emptyList(),
                Collections.singletonList(new MetricSpec(null, "pv", MetricAggregation.COUNT, null)),
                filters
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
