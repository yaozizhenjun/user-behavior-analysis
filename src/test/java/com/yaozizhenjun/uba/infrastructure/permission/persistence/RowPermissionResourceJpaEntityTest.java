package com.yaozizhenjun.uba.infrastructure.permission.persistence;

import com.yaozizhenjun.uba.domain.permission.model.ResourceType;
import com.yaozizhenjun.uba.domain.permission.model.RowPermissionResource;
import org.hibernate.StaleStateException;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import javax.persistence.EntityManager;
import javax.persistence.EntityManagerFactory;
import javax.persistence.EntityTransaction;

import static org.assertj.core.api.Assertions.assertThatThrownBy;

@SpringBootTest
class RowPermissionResourceJpaEntityTest {

    @Autowired
    private EntityManagerFactory entityManagerFactory;

    @Test
    void rejectsConcurrentPolicyVersionUpdates() {
        Long resourceKey = createResource();
        EntityManager firstManager = entityManagerFactory.createEntityManager();
        EntityManager secondManager = entityManagerFactory.createEntityManager();
        EntityTransaction firstTransaction = firstManager.getTransaction();
        EntityTransaction secondTransaction = secondManager.getTransaction();
        try {
            firstTransaction.begin();
            secondTransaction.begin();
            RowPermissionResourceJpaEntity first = firstManager.find(
                    RowPermissionResourceJpaEntity.class, resourceKey);
            RowPermissionResourceJpaEntity second = secondManager.find(
                    RowPermissionResourceJpaEntity.class, resourceKey);

            RowPermissionResource firstUpdate = first.toDomain();
            firstUpdate.bumpPolicyVersion();
            first.updateFrom(firstUpdate);
            firstTransaction.commit();

            RowPermissionResource secondUpdate = second.toDomain();
            secondUpdate.bumpPolicyVersion();
            second.updateFrom(secondUpdate);

            assertThatThrownBy(secondTransaction::commit)
                    .hasRootCauseInstanceOf(StaleStateException.class);
        } finally {
            if (firstTransaction.isActive()) {
                firstTransaction.rollback();
            }
            if (secondTransaction.isActive()) {
                secondTransaction.rollback();
            }
            firstManager.close();
            secondManager.close();
        }
    }

    private Long createResource() {
        EntityManager manager = entityManagerFactory.createEntityManager();
        EntityTransaction transaction = manager.getTransaction();
        try {
            transaction.begin();
            RowPermissionResourceJpaEntity entity = RowPermissionResourceJpaEntity.fromDomain(
                    RowPermissionResource.create("EV_OPT_LOCK", "Optimistic lock event", ResourceType.EVENT));
            manager.persist(entity);
            transaction.commit();
            return entity.getId();
        } finally {
            if (transaction.isActive()) {
                transaction.rollback();
            }
            manager.close();
        }
    }
}
