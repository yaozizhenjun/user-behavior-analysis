package com.yaozizhenjun.uba.application.permission;

import com.yaozizhenjun.uba.domain.analysis.model.AnalysisConfig;
import com.yaozizhenjun.uba.domain.analysis.model.FilterCondition;
import com.yaozizhenjun.uba.domain.analysis.model.FilterTree;
import com.yaozizhenjun.uba.domain.permission.model.ResolvedRowFilter;
import com.yaozizhenjun.uba.domain.permission.model.RowPermissionDecision;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

@Component
public class AnalysisRowPermissionEnhancer {

    public AnalysisConfig enhance(AnalysisConfig original, RowPermissionDecision decision) {
        List<FilterCondition> filters = new ArrayList<FilterCondition>(
                decision.getFilters().size());
        for (ResolvedRowFilter rowFilter : decision.getFilters()) {
            filters.add(rowFilter.isAlwaysFalse()
                    ? FilterCondition.alwaysFalse()
                    : new FilterCondition(
                            rowFilter.getFieldName(),
                            rowFilter.getOperator().name(),
                            rowFilter.getValues()
                    ));
        }
        return new AnalysisConfig(
                original.getResource(),
                original.getTimeRange(),
                original.getTimeGranularity(),
                original.getDimensions(),
                original.getMetrics(),
                FilterTree.and(original.getFilters(), filters)
        );
    }
}
