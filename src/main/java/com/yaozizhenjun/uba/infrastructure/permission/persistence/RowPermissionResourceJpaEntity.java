package com.yaozizhenjun.uba.infrastructure.permission.persistence;

import com.yaozizhenjun.uba.domain.permission.model.ResourceType;
import com.yaozizhenjun.uba.domain.permission.model.RowPermissionResource;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.EnumType;
import javax.persistence.Enumerated;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.Table;
import javax.persistence.Version;
import java.time.LocalDateTime;

@Entity
@Table(name = "row_permission_resource")
public class RowPermissionResourceJpaEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "resource_id", nullable = false, unique = true, length = 64)
    private String resourceId;

    @Column(name = "resource_name", nullable = false, length = 128)
    private String resourceName;

    @Enumerated(EnumType.STRING)
    @Column(name = "resource_type", nullable = false, length = 32)
    private ResourceType resourceType;

    @Column(name = "enabled", nullable = false)
    private boolean enabled;

    @Column(name = "rule_count", nullable = false)
    private int ruleCount;

    @Column(name = "policy_version", nullable = false)
    private long policyVersion;

    @Version
    @Column(name = "lock_version", nullable = false)
    private long lockVersion;

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;

    protected RowPermissionResourceJpaEntity() {
    }

    static RowPermissionResourceJpaEntity fromDomain(RowPermissionResource resource) {
        RowPermissionResourceJpaEntity entity = new RowPermissionResourceJpaEntity();
        entity.id = resource.getId();
        entity.updateFrom(resource);
        return entity;
    }

    void updateFrom(RowPermissionResource resource) {
        this.resourceId = resource.getResourceId();
        this.resourceName = resource.getResourceName();
        this.resourceType = resource.getResourceType();
        this.enabled = resource.isEnabled();
        this.ruleCount = resource.getRuleCount();
        this.policyVersion = resource.getPolicyVersion();
        this.createdAt = resource.getCreatedAt();
        this.updatedAt = resource.getUpdatedAt();
    }

    RowPermissionResource toDomain() {
        return RowPermissionResource.reconstitute(
                id, resourceId, resourceName, resourceType, enabled,
                ruleCount, policyVersion, createdAt, updatedAt
        );
    }

    Long getId() {
        return id;
    }
}
