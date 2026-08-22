package com.yaozizhenjun.uba.infrastructure.permission.persistence;

import com.yaozizhenjun.uba.domain.permission.model.RuleStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

interface SpringDataRowPermissionRuleRepository
        extends JpaRepository<RowPermissionRuleJpaEntity, Long> {
    List<RowPermissionRuleJpaEntity> findByResourceIdOrderByCreatedAtDesc(String resourceId);

    List<RowPermissionRuleJpaEntity> findByResourceIdAndStatus(String resourceId, RuleStatus status);

    long countByResourceId(String resourceId);

    void deleteByResourceId(String resourceId);
}
