package com.yaozizhenjun.uba.infrastructure.config;

import com.yaozizhenjun.uba.application.port.UserPermissionContextProvider;
import com.yaozizhenjun.uba.domain.acceleration.rule.AccelerationRule;
import com.yaozizhenjun.uba.domain.acceleration.rule.MaterializedViewMatchRule;
import com.yaozizhenjun.uba.domain.acceleration.rule.PartitionPruningRule;
import com.yaozizhenjun.uba.domain.acceleration.rule.PrefixIndexMatchRule;
import com.yaozizhenjun.uba.domain.acceleration.rule.RollingMetricRewriteRule;
import com.yaozizhenjun.uba.domain.acceleration.service.AccelerationPlanSelector;
import com.yaozizhenjun.uba.domain.acceleration.service.AccelerationPlanner;
import com.yaozizhenjun.uba.domain.acceleration.service.LowestCostAccelerationPlanSelector;
import com.yaozizhenjun.uba.domain.query.service.LogicalQueryPlanBuilder;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import com.yaozizhenjun.uba.shared.exception.PermissionContextUnavailableException;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

@Configuration
public class DomainServiceConfiguration {

    @Bean
    public LogicalQueryPlanBuilder logicalQueryPlanBuilder() {
        return new LogicalQueryPlanBuilder();
    }

    @Bean
    public PartitionPruningRule partitionPruningRule() {
        return new PartitionPruningRule();
    }

    @Bean
    public RollingMetricRewriteRule rollingMetricRewriteRule() {
        return new RollingMetricRewriteRule();
    }

    @Bean
    public MaterializedViewMatchRule materializedViewMatchRule() {
        return new MaterializedViewMatchRule();
    }

    @Bean
    public PrefixIndexMatchRule prefixIndexMatchRule() {
        return new PrefixIndexMatchRule();
    }

    @Bean
    public AccelerationPlanSelector accelerationPlanSelector() {
        return new LowestCostAccelerationPlanSelector();
    }

    @Bean
    public AccelerationPlanner accelerationPlanner(List<AccelerationRule> rules,
                                                   AccelerationPlanSelector selector) {
        return new AccelerationPlanner(rules, selector);
    }

    @Bean
    @ConditionalOnMissingBean(UserPermissionContextProvider.class)
    public UserPermissionContextProvider userPermissionContextProvider() {
        return userId -> {
            throw new PermissionContextUnavailableException(
                    "No trusted user permission context provider is configured for user " + userId);
        };
    }
}
