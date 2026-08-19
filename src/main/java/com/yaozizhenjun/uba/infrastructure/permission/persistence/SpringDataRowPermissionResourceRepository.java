package com.yaozizhenjun.uba.infrastructure.permission.persistence;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

interface SpringDataRowPermissionResourceRepository
        extends JpaRepository<RowPermissionResourceJpaEntity, Long> {
    Optional<RowPermissionResourceJpaEntity> findByResourceId(String resourceId);

    boolean existsByResourceId(String resourceId);

    List<RowPermissionResourceJpaEntity> findAllByOrderByCreatedAtDesc();
}
