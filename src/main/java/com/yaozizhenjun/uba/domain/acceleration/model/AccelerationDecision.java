package com.yaozizhenjun.uba.domain.acceleration.model;

import com.yaozizhenjun.uba.domain.query.model.LogicalQueryPlan;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class AccelerationDecision {

    private final LogicalQueryPlan originalPlan;
    private final List<AccelerationPlan> candidatePlans;
    private final AccelerationPlan selectedPlan;

    public AccelerationDecision(LogicalQueryPlan originalPlan,
                                List<AccelerationPlan> candidatePlans,
                                AccelerationPlan selectedPlan) {
        this.originalPlan = originalPlan;
        this.candidatePlans = candidatePlans == null
                ? Collections.<AccelerationPlan>emptyList()
                : Collections.unmodifiableList(new ArrayList<AccelerationPlan>(candidatePlans));
        this.selectedPlan = selectedPlan;
    }

    public LogicalQueryPlan getOriginalPlan() {
        return originalPlan;
    }

    public List<AccelerationPlan> getCandidatePlans() {
        return candidatePlans;
    }

    public AccelerationPlan getSelectedPlan() {
        return selectedPlan;
    }
}
