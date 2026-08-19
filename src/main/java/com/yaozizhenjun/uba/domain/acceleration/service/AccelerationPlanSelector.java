package com.yaozizhenjun.uba.domain.acceleration.service;

import com.yaozizhenjun.uba.domain.acceleration.model.AccelerationContext;
import com.yaozizhenjun.uba.domain.acceleration.model.AccelerationPlan;

import java.util.List;

public interface AccelerationPlanSelector {

    AccelerationPlan select(List<AccelerationPlan> candidatePlans, AccelerationContext context);
}
