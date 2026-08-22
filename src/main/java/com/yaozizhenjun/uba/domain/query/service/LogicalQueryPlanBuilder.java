package com.yaozizhenjun.uba.domain.query.service;

import com.yaozizhenjun.uba.domain.analysis.model.AnalysisConfig;
import com.yaozizhenjun.uba.domain.analysis.model.DimensionSpec;
import com.yaozizhenjun.uba.domain.analysis.model.FilterCondition;
import com.yaozizhenjun.uba.domain.analysis.model.FilterTree;
import com.yaozizhenjun.uba.domain.analysis.model.MetricSpec;
import com.yaozizhenjun.uba.domain.query.model.LogicalQueryPlan;
import com.yaozizhenjun.uba.domain.query.model.QueryDimension;
import com.yaozizhenjun.uba.domain.query.model.QueryFilter;
import com.yaozizhenjun.uba.domain.query.model.QueryFilterTree;
import com.yaozizhenjun.uba.domain.query.model.QueryMeasure;
import com.yaozizhenjun.uba.domain.query.model.QuerySignature;
import com.yaozizhenjun.uba.domain.query.model.QueryTimeWindow;

import java.util.ArrayList;
import java.util.List;

public class LogicalQueryPlanBuilder {

    public LogicalQueryPlan build(AnalysisConfig config) {
        List<QueryDimension> dimensions = toDimensions(config.getDimensions());
        List<QueryMeasure> measures = toMeasures(config.getMetrics());
        QueryFilterTree filterTree = toFilterTree(config.getFilters());
        QueryTimeWindow timeWindow = new QueryTimeWindow(
                config.getTimeRange().getStartDate(),
                config.getTimeRange().getEndDate(),
                maxRollingWindowDays(measures)
        );
        return new LogicalQueryPlan(
                config.getResource(),
                timeWindow,
                config.getTimeGranularity(),
                dimensions,
                measures,
                filterTree,
                buildSignature(config)
        );
    }

    private List<QueryDimension> toDimensions(List<DimensionSpec> dimensionSpecs) {
        List<QueryDimension> dimensions = new ArrayList<QueryDimension>();
        for (DimensionSpec spec : dimensionSpecs) {
            dimensions.add(new QueryDimension(spec.getField(), spec.getAlias()));
        }
        return dimensions;
    }

    private List<QueryMeasure> toMeasures(List<MetricSpec> metricSpecs) {
        List<QueryMeasure> measures = new ArrayList<QueryMeasure>();
        for (MetricSpec spec : metricSpecs) {
            measures.add(new QueryMeasure(
                    spec.getField(),
                    spec.getAlias(),
                    spec.getAggregation(),
                    spec.getRollingWindowDays()
            ));
        }
        return measures;
    }

    private List<QueryFilter> toFilters(List<FilterCondition> conditions) {
        List<QueryFilter> filters = new ArrayList<QueryFilter>();
        for (FilterCondition condition : conditions) {
            filters.add(condition.isAlwaysFalse()
                    ? QueryFilter.alwaysFalse()
                    : new QueryFilter(condition.getField(), condition.getOperator(), condition.getValues()));
        }
        return filters;
    }

    private QueryFilterTree toFilterTree(FilterTree source) {
        List<QueryFilterTree> groups = new ArrayList<QueryFilterTree>();
        for (FilterTree group : source.getGroups()) {
            groups.add(toFilterTree(group));
        }
        return new QueryFilterTree(source.getRelation(), toFilters(source.getConditions()), groups);
    }

    private int maxRollingWindowDays(List<QueryMeasure> measures) {
        int max = 1;
        for (QueryMeasure measure : measures) {
            if (measure.getRollingWindowDays() != null && measure.getRollingWindowDays() > max) {
                max = measure.getRollingWindowDays();
            }
        }
        return max;
    }

    private QuerySignature buildSignature(AnalysisConfig config) {
        StringBuilder signature = new StringBuilder();
        signature.append(config.getResource().getResourceId())
                .append("|").append(config.getTimeRange().getStartDate())
                .append("|").append(config.getTimeRange().getEndDate())
                .append("|").append(config.getTimeGranularity());
        for (DimensionSpec dimension : config.getDimensions()) {
            signature.append("|d:").append(dimension.getField()).append(":").append(dimension.getAlias());
        }
        for (MetricSpec metric : config.getMetrics()) {
            signature.append("|m:").append(metric.getField())
                    .append(":").append(metric.getAggregation())
                    .append(":").append(metric.getRollingWindowDays());
        }
        appendFilterTreeSignature(signature, config.getFilters());
        return new QuerySignature(signature.toString());
    }

    private void appendFilterTreeSignature(StringBuilder signature,
                                           FilterTree tree) {
        signature.append("|group:").append(tree.getRelation()).append("[");
        for (FilterCondition filter : tree.getConditions()) {
            if (filter.isAlwaysFalse()) {
                signature.append("|f:ALWAYS_FALSE");
            } else {
                signature.append("|f:").append(filter.getField())
                        .append(":").append(filter.getOperator())
                        .append(":").append(filter.getValues());
            }
        }
        for (FilterTree group : tree.getGroups()) {
            appendFilterTreeSignature(signature, group);
        }
        signature.append("]");
    }
}
