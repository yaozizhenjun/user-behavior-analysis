package com.yaozizhenjun.uba.infrastructure.permission.persistence;

import com.yaozizhenjun.uba.domain.permission.model.RowPermissionResource;
import com.yaozizhenjun.uba.domain.permission.repository.RowPermissionResourceRepository;
import org.springframework.stereotype.Repository;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Repository
public class JpaRowPermissionResourceRepository implements RowPermissionResourceRepository {

    private final SpringDataRowPermissionResourceRepository jpaRepository;

    public JpaRowPermissionResourceRepository(SpringDataRowPermissionResourceRepository jpaRepository) {
        this.jpaRepository = jpaRepository;
    }

    @Override
    public Optional<RowPermissionResource> findByResourceId(String resourceId) {
        Optional<RowPermissionResourceJpaEntity> entity = jpaRepository.findByResourceId(resourceId);
        return entity.isPresent()
                ? Optional.of(entity.get().toDomain())
                : Optional.<RowPermissionResource>empty();
    }

    @Override
    public boolean existsByResourceId(String resourceId) {
        return jpaRepository.existsByResourceId(resourceId);
    }

    @Override
    public List<RowPermissionResource> findAllOrderByCreatedAtDesc() {
        List<RowPermissionResource> resources = new ArrayList<RowPermissionResource>();
        for (RowPermissionResourceJpaEntity entity : jpaRepository.findAllByOrderByCreatedAtDesc()) {
            resources.add(entity.toDomain());
        }
        return resources;
    }

    @Override
    public RowPermissionResource save(RowPermissionResource resource) {
        RowPermissionResourceJpaEntity entity;
        if (resource.getId() == null) {
            entity = RowPermissionResourceJpaEntity.fromDomain(resource);
        } else {
            entity = jpaRepository.findById(resource.getId())
                    .orElseGet(() -> RowPermissionResourceJpaEntity.fromDomain(resource));
            entity.updateFrom(resource);
        }
        return jpaRepository.save(entity).toDomain();
    }

    @Override
    public void delete(RowPermissionResource resource) {
        if (resource.getId() != null) {
            jpaRepository.deleteById(resource.getId());
        }
    }
}
