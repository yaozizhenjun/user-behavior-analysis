package com.yaozizhenjun.uba.domain.acceleration.model;

import com.yaozizhenjun.uba.domain.query.model.LogicalQueryPlan;
import com.yaozizhenjun.uba.domain.query.model.QuerySignature;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class AccelerationPlan {

    private final String planId;
    private final LogicalQueryPlan originalPlan;
    private final LogicalQueryPlan optimizedPlan;
    private final EngineType targetEngine;
    private final List<AccelerationCandidate> candidates;
    private final CostEstimate costEstimate;
    private final boolean executable;
    private final String reason;
    private final QuerySignature cacheSignature;

    public AccelerationPlan(LogicalQueryPlan originalPlan,
                            LogicalQueryPlan optimizedPlan,
                            EngineType targetEngine,
                            List<AccelerationCandidate> candidates,
                            QuerySignature cacheSignature) {
        this("default",
                originalPlan,
                optimizedPlan,
                targetEngine,
                candidates,
                new CostEstimate(0L, 1000, 1000),
                true,
                "default acceleration plan",
                cacheSignature);
    }

    public AccelerationPlan(String planId,
                            LogicalQueryPlan originalPlan,
                            LogicalQueryPlan optimizedPlan,
                            EngineType targetEngine,
                            List<AccelerationCandidate> candidates,
                            CostEstimate costEstimate,
                            boolean executable,
                            String reason,
                            QuerySignature cacheSignature) {
        this.planId = planId;
        this.originalPlan = originalPlan;
        this.optimizedPlan = optimizedPlan;
        this.targetEngine = targetEngine;
        this.candidates = candidates == null
                ? Collections.<AccelerationCandidate>emptyList()
                : Collections.unmodifiableList(new ArrayList<AccelerationCandidate>(candidates));
        this.costEstimate = costEstimate;
        this.executable = executable;
        this.reason = reason;
        this.cacheSignature = cacheSignature;
    }

    public String getPlanId() {
        return planId;
    }

    public LogicalQueryPlan getOriginalPlan() {
        return originalPlan;
    }

    public LogicalQueryPlan getOptimizedPlan() {
        return optimizedPlan;
    }

    public EngineType getTargetEngine() {
        return targetEngine;
    }

    public List<AccelerationCandidate> getCandidates() {
        return candidates;
    }

    public CostEstimate getCostEstimate() {
        return costEstimate;
    }

    public boolean isExecutable() {
        return executable;
    }

    public String getReason() {
        return reason;
    }

    public QuerySignature getCacheSignature() {
        return cacheSignature;
    }

    public boolean contains(AccelerationType type) {
        for (AccelerationCandidate candidate : candidates) {
            if (type.equals(candidate.getType()) && candidate.isSelected()) {
                return true;
            }
        }
        return false;
    }
}
