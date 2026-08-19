package com.yaozizhenjun.uba.application.port;

import com.yaozizhenjun.uba.domain.acceleration.model.AccelerationContext;
import com.yaozizhenjun.uba.domain.acceleration.model.AccelerationPlan;
import com.yaozizhenjun.uba.domain.query.model.LogicalQueryPlan;

public interface AnalysisCacheKeyBuilder {

    String build(LogicalQueryPlan logicalPlan,
                 AccelerationPlan accelerationPlan,
                 AccelerationContext context);
}
