package com.yaozizhenjun.uba.infrastructure.permission.persistence;

import com.yaozizhenjun.uba.domain.permission.model.RowPermissionRule;
import com.yaozizhenjun.uba.domain.permission.model.RuleStatus;
import com.yaozizhenjun.uba.domain.permission.repository.RowPermissionRuleRepository;
import org.springframework.stereotype.Repository;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Repository
public class JpaRowPermissionRuleRepository implements RowPermissionRuleRepository {

    private final SpringDataRowPermissionRuleRepository jpaRepository;

    public JpaRowPermissionRuleRepository(SpringDataRowPermissionRuleRepository jpaRepository) {
        this.jpaRepository = jpaRepository;
    }

    @Override
    public Optional<RowPermissionRule> findById(Long ruleId) {
        Optional<RowPermissionRuleJpaEntity> entity = jpaRepository.findById(ruleId);
        return entity.isPresent()
                ? Optional.of(entity.get().toDomain())
                : Optional.<RowPermissionRule>empty();
    }

    @Override
    public List<RowPermissionRule> findByResourceIdOrderByCreatedAtDesc(String resourceId) {
        return toDomain(jpaRepository.findByResourceIdOrderByCreatedAtDesc(resourceId));
    }

    @Override
    public List<RowPermissionRule> findByResourceIdAndStatus(String resourceId, RuleStatus status) {
        return toDomain(jpaRepository.findByResourceIdAndStatus(resourceId, status));
    }

    @Override
    public long countByResourceId(String resourceId) {
        return jpaRepository.countByResourceId(resourceId);
    }

    @Override
    public RowPermissionRule save(RowPermissionRule rule) {
        RowPermissionRuleJpaEntity entity;
        if (rule.getId() == null) {
            entity = RowPermissionRuleJpaEntity.fromDomain(rule);
        } else {
            entity = jpaRepository.findById(rule.getId())
                    .orElseGet(() -> RowPermissionRuleJpaEntity.fromDomain(rule));
            entity.updateFrom(rule);
        }
        return jpaRepository.save(entity).toDomain();
    }

    @Override
    public void delete(RowPermissionRule rule) {
        if (rule.getId() != null) {
            jpaRepository.deleteById(rule.getId());
        }
    }

    @Override
    public void deleteByResourceId(String resourceId) {
        jpaRepository.deleteByResourceId(resourceId);
    }

    private List<RowPermissionRule> toDomain(List<RowPermissionRuleJpaEntity> entities) {
        List<RowPermissionRule> rules = new ArrayList<RowPermissionRule>();
        for (RowPermissionRuleJpaEntity entity : entities) {
            rules.add(entity.toDomain());
        }
        return rules;
    }
}
