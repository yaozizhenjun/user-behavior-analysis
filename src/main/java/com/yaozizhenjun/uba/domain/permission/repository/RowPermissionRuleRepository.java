package com.yaozizhenjun.uba.domain.permission.repository;

import com.yaozizhenjun.uba.domain.permission.model.RowPermissionRule;
import com.yaozizhenjun.uba.domain.permission.model.RuleStatus;

import java.util.List;
import java.util.Optional;

public interface RowPermissionRuleRepository {
    Optional<RowPermissionRule> findById(Long ruleId);

    List<RowPermissionRule> findByResourceIdOrderByCreatedAtDesc(String resourceId);

    List<RowPermissionRule> findByResourceIdAndStatus(String resourceId, RuleStatus status);

    long countByResourceId(String resourceId);

    RowPermissionRule save(RowPermissionRule rule);

    void delete(RowPermissionRule rule);

    void deleteByResourceId(String resourceId);
}
