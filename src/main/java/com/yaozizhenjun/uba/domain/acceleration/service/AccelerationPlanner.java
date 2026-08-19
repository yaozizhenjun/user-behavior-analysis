package com.yaozizhenjun.uba.domain.acceleration.service;

import com.yaozizhenjun.uba.domain.acceleration.model.AccelerationCandidate;
import com.yaozizhenjun.uba.domain.acceleration.model.AccelerationContext;
import com.yaozizhenjun.uba.domain.acceleration.model.AccelerationDecision;
import com.yaozizhenjun.uba.domain.acceleration.model.AccelerationPlan;
import com.yaozizhenjun.uba.domain.acceleration.model.AccelerationType;
import com.yaozizhenjun.uba.domain.acceleration.model.CostEstimate;
import com.yaozizhenjun.uba.domain.acceleration.rule.AccelerationRule;
import com.yaozizhenjun.uba.domain.query.model.LogicalQueryPlan;
import com.yaozizhenjun.uba.domain.query.model.QuerySignature;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

public class AccelerationPlanner {

    private final List<AccelerationRule> rules;
    private final AccelerationPlanSelector selector;

    public AccelerationPlanner(List<AccelerationRule> rules, AccelerationPlanSelector selector) {
        this.rules = new ArrayList<AccelerationRule>(rules);
        this.selector = selector;
        Collections.sort(this.rules, new Comparator<AccelerationRule>() {
            @Override
            public int compare(AccelerationRule left, AccelerationRule right) {
                return left.order() - right.order();
            }
        });
    }

    public AccelerationDecision plan(LogicalQueryPlan logicalQueryPlan, AccelerationContext context) {
        List<AccelerationCandidate> candidates = new ArrayList<AccelerationCandidate>();
        for (AccelerationRule rule : rules) {
            if (rule.supports(logicalQueryPlan, context)) {
                candidates.add(rule.apply(logicalQueryPlan, context));
            }
        }
        List<AccelerationPlan> candidatePlans = buildCandidatePlans(logicalQueryPlan, context, candidates);
        AccelerationPlan selectedPlan = selector.select(candidatePlans, context);
        return new AccelerationDecision(logicalQueryPlan, candidatePlans, selectedPlan);
    }

    private List<AccelerationPlan> buildCandidatePlans(LogicalQueryPlan logicalQueryPlan,
                                                       AccelerationContext context,
                                                       List<AccelerationCandidate> candidates) {
        List<AccelerationPlan> plans = new ArrayList<AccelerationPlan>();
        plans.add(createPlan("BASELINE", logicalQueryPlan, context, Collections.<AccelerationCandidate>emptyList()));

        List<AccelerationCandidate> selectedCandidates = new ArrayList<AccelerationCandidate>();
        for (AccelerationCandidate candidate : candidates) {
            if (!candidate.isSelected()) {
                continue;
            }
            selectedCandidates.add(candidate);
            plans.add(createPlan(buildPlanId(selectedCandidates), logicalQueryPlan, context, selectedCandidates));
        }
        return plans;
    }

    private AccelerationPlan createPlan(String planId,
                                        LogicalQueryPlan logicalQueryPlan,
                                        AccelerationContext context,
                                        List<AccelerationCandidate> selectedCandidates) {
        List<AccelerationCandidate> immutableCandidates = new ArrayList<AccelerationCandidate>(selectedCandidates);
        QuerySignature cacheSignature = new QuerySignature(
                logicalQueryPlan.getSignature().getValue()
                        + "|engine=" + context.getEngineType()
                        + "|plan=" + planId
        );
        return new AccelerationPlan(
                planId,
                logicalQueryPlan,
                logicalQueryPlan,
                context.getEngineType(),
                immutableCandidates,
                estimate(logicalQueryPlan, immutableCandidates),
                true,
                immutableCandidates.isEmpty() ? "no acceleration strategy selected" : "selected acceleration strategies are applied",
                cacheSignature
        );
    }

    private String buildPlanId(List<AccelerationCandidate> selectedCandidates) {
        StringBuilder builder = new StringBuilder();
        for (AccelerationCandidate candidate : selectedCandidates) {
            if (builder.length() > 0) {
                builder.append("+");
            }
            builder.append(candidate.getType().name());
        }
        return builder.toString();
    }

    private CostEstimate estimate(LogicalQueryPlan logicalQueryPlan,
                                  List<AccelerationCandidate> selectedCandidates) {
        int baseCost = 1000
                + logicalQueryPlan.getDimensions().size() * 80
                + logicalQueryPlan.getMeasures().size() * 100
                + logicalQueryPlan.getFilters().size() * 40;
        if (logicalQueryPlan.hasRollingMeasure()) {
            baseCost += 500;
        }

        int benefit = 0;
        for (AccelerationCandidate candidate : selectedCandidates) {
            benefit += benefitOf(candidate.getType());
        }

        int estimatedCost = Math.max(10, baseCost - benefit);
        long estimatedRows = estimatedCost * 1000L;
        int priority = selectedCandidates.isEmpty()
                ? 1000
                : selectedCandidates.get(selectedCandidates.size() - 1).getCostEstimate().getPriority();
        return new CostEstimate(estimatedRows, estimatedCost, priority);
    }

    private int benefitOf(AccelerationType accelerationType) {
        if (AccelerationType.MATERIALIZED_VIEW_MATCH.equals(accelerationType)) {
            return 700;
        }
        if (AccelerationType.RESULT_CACHE.equals(accelerationType)) {
            return 650;
        }
        if (AccelerationType.ROLLING_METRIC_REWRITE.equals(accelerationType)) {
            return 350;
        }
        if (AccelerationType.PARTITION_PRUNING.equals(accelerationType)) {
            return 280;
        }
        if (AccelerationType.PREFIX_INDEX_MATCH.equals(accelerationType)) {
            return 160;
        }
        return 0;
    }
}
