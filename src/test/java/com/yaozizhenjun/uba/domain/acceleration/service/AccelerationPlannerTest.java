package com.yaozizhenjun.uba.domain.acceleration.service;

import com.yaozizhenjun.uba.domain.acceleration.model.AccelerationContext;
import com.yaozizhenjun.uba.domain.acceleration.model.AccelerationDecision;
import com.yaozizhenjun.uba.domain.acceleration.model.AccelerationPlan;
import com.yaozizhenjun.uba.domain.acceleration.model.AccelerationType;
import com.yaozizhenjun.uba.domain.acceleration.model.EngineCapability;
import com.yaozizhenjun.uba.domain.acceleration.model.EngineType;
import com.yaozizhenjun.uba.domain.acceleration.model.FreshnessRequirement;
import com.yaozizhenjun.uba.domain.acceleration.rule.AccelerationRule;
import com.yaozizhenjun.uba.domain.acceleration.rule.MaterializedViewMatchRule;
import com.yaozizhenjun.uba.domain.acceleration.rule.PartitionPruningRule;
import com.yaozizhenjun.uba.domain.acceleration.rule.PrefixIndexMatchRule;
import com.yaozizhenjun.uba.domain.acceleration.rule.RollingMetricRewriteRule;
import com.yaozizhenjun.uba.domain.analysis.model.MetricAggregation;
import com.yaozizhenjun.uba.domain.analysis.model.ResourceRef;
import com.yaozizhenjun.uba.domain.analysis.model.TimeGranularity;
import com.yaozizhenjun.uba.domain.query.model.LogicalQueryPlan;
import com.yaozizhenjun.uba.domain.query.model.QueryDimension;
import com.yaozizhenjun.uba.domain.query.model.QueryMeasure;
import com.yaozizhenjun.uba.domain.query.model.QuerySignature;
import com.yaozizhenjun.uba.domain.query.model.QueryTimeWindow;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class AccelerationPlannerTest {

    @Test
    void generateMultipleCandidatePlansAndSelectLowestCostPlan() {
        AccelerationPlanner planner = new AccelerationPlanner(rules(), new LowestCostAccelerationPlanSelector());

        AccelerationDecision decision = planner.plan(rollingPlan(), context(false));

        assertThat(decision.getCandidatePlans()).hasSize(4);
        assertThat(decision.getSelectedPlan().getPlanId())
                .isEqualTo("PARTITION_PRUNING+ROLLING_METRIC_REWRITE+PREFIX_INDEX_MATCH");
        assertThat(decision.getSelectedPlan().contains(AccelerationType.PARTITION_PRUNING)).isTrue();
        assertThat(decision.getSelectedPlan().contains(AccelerationType.ROLLING_METRIC_REWRITE)).isTrue();
        assertThat(decision.getSelectedPlan().contains(AccelerationType.PREFIX_INDEX_MATCH)).isTrue();
        assertThat(decision.getSelectedPlan().getCostEstimate().getEstimatedCost())
                .isLessThan(baseline(decision).getCostEstimate().getEstimatedCost());
    }

    @Test
    void skipUnavailableMaterializedViewCandidate() {
        AccelerationPlanner planner = new AccelerationPlanner(rules(), new LowestCostAccelerationPlanSelector());

        AccelerationDecision decision = planner.plan(rollingPlan(), context(false));

        assertThat(decision.getCandidatePlans()).extracting("planId")
                .doesNotContain("MATERIALIZED_VIEW_MATCH");
    }

    private List<AccelerationRule> rules() {
        return Arrays.<AccelerationRule>asList(
                new PartitionPruningRule(),
                new RollingMetricRewriteRule(),
                new MaterializedViewMatchRule(),
                new PrefixIndexMatchRule()
        );
    }

    private LogicalQueryPlan rollingPlan() {
        return new LogicalQueryPlan(
                new ResourceRef("event_payment", "EVENT", "event_table"),
                new QueryTimeWindow(LocalDate.parse("2026-07-01"), LocalDate.parse("2026-07-03"), 7),
                TimeGranularity.DAY,
                Collections.singletonList(new QueryDimension("city", "city")),
                Collections.singletonList(new QueryMeasure("user_id", "user_cnt_last_7d", MetricAggregation.COUNT_DISTINCT, 7)),
                Collections.emptyList(),
                new QuerySignature("test")
        );
    }

    private AccelerationContext context(boolean preRun) {
        return new AccelerationContext(
                EngineType.STARROCKS,
                "tenant",
                "user",
                preRun,
                EngineCapability.starRocksDefault(),
                FreshnessRequirement.realtime()
        );
    }

    private AccelerationPlan baseline(AccelerationDecision decision) {
        for (AccelerationPlan plan : decision.getCandidatePlans()) {
            if ("BASELINE".equals(plan.getPlanId())) {
                return plan;
            }
        }
        throw new AssertionError("baseline plan not found");
    }
}
