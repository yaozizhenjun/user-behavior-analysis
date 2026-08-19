package com.yaozizhenjun.uba.domain.permission.repository;

import com.yaozizhenjun.uba.domain.permission.model.RowPermissionResource;

import java.util.List;
import java.util.Optional;

public interface RowPermissionResourceRepository {
    Optional<RowPermissionResource> findByResourceId(String resourceId);

    boolean existsByResourceId(String resourceId);

    List<RowPermissionResource> findAllOrderByCreatedAtDesc();

    RowPermissionResource save(RowPermissionResource resource);

    void delete(RowPermissionResource resource);
}
