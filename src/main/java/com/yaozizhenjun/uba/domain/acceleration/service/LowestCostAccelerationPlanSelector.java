package com.yaozizhenjun.uba.domain.acceleration.service;

import com.yaozizhenjun.uba.domain.acceleration.model.AccelerationContext;
import com.yaozizhenjun.uba.domain.acceleration.model.AccelerationPlan;

import java.util.List;

public class LowestCostAccelerationPlanSelector implements AccelerationPlanSelector {

    @Override
    public AccelerationPlan select(List<AccelerationPlan> candidatePlans, AccelerationContext context) {
        if (candidatePlans == null || candidatePlans.isEmpty()) {
            throw new IllegalArgumentException("candidatePlans must not be empty");
        }

        AccelerationPlan best = null;
        for (AccelerationPlan candidatePlan : candidatePlans) {
            if (!candidatePlan.isExecutable()) {
                continue;
            }
            if (best == null || candidatePlan.getCostEstimate().betterThan(best.getCostEstimate())) {
                best = candidatePlan;
            }
        }

        if (best == null) {
            throw new IllegalStateException("No executable acceleration plan found");
        }
        return best;
    }
}
