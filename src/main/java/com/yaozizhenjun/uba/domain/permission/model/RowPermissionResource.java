package com.yaozizhenjun.uba.domain.permission.model;

import java.time.LocalDateTime;

public class RowPermissionResource {

    private final Long id;
    private final String resourceId;
    private final String resourceName;
    private final ResourceType resourceType;
    private final boolean enabled;
    private int ruleCount;
    private long policyVersion;
    private final LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    private RowPermissionResource(Long id,
                                  String resourceId,
                                  String resourceName,
                                  ResourceType resourceType,
                                  boolean enabled,
                                  int ruleCount,
                                  long policyVersion,
                                  LocalDateTime createdAt,
                                  LocalDateTime updatedAt) {
        this.id = id;
        this.resourceId = requireText(resourceId, "Resource ID is required");
        this.resourceName = requireText(resourceName, "Resource name is required");
        this.resourceType = requireNonNull(resourceType, "Resource type is required");
        this.enabled = enabled;
        this.ruleCount = ruleCount;
        this.policyVersion = policyVersion;
        this.createdAt = createdAt == null ? LocalDateTime.now() : createdAt;
        this.updatedAt = updatedAt == null ? this.createdAt : updatedAt;
    }

    public static RowPermissionResource create(String resourceId, String resourceName, ResourceType resourceType) {
        LocalDateTime now = LocalDateTime.now();
        return new RowPermissionResource(null, resourceId, resourceName, resourceType,
                true, 0, 0L, now, now);
    }

    public static RowPermissionResource reconstitute(Long id,
                                                     String resourceId,
                                                     String resourceName,
                                                     ResourceType resourceType,
                                                     boolean enabled,
                                                     int ruleCount,
                                                     long policyVersion,
                                                     LocalDateTime createdAt,
                                                     LocalDateTime updatedAt) {
        return new RowPermissionResource(id, resourceId, resourceName, resourceType,
                enabled, ruleCount, policyVersion, createdAt, updatedAt);
    }

    public void refreshRuleCount(long count) {
        this.ruleCount = (int) count;
        this.updatedAt = LocalDateTime.now();
    }

    public void bumpPolicyVersion() {
        this.policyVersion++;
        this.updatedAt = LocalDateTime.now();
    }

    public Long getId() {
        return id;
    }

    public String getResourceId() {
        return resourceId;
    }

    public String getResourceName() {
        return resourceName;
    }

    public ResourceType getResourceType() {
        return resourceType;
    }

    public boolean isEnabled() {
        return enabled;
    }

    public int getRuleCount() {
        return ruleCount;
    }

    public long getPolicyVersion() {
        return policyVersion;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    private static String requireText(String value, String message) {
        if (value == null || value.trim().isEmpty()) {
            throw new IllegalArgumentException(message);
        }
        return value;
    }

    private static <T> T requireNonNull(T value, String message) {
        if (value == null) {
            throw new IllegalArgumentException(message);
        }
        return value;
    }
}
