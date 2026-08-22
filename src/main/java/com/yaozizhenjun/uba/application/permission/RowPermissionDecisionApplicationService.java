package com.yaozizhenjun.uba.application.permission;

import com.yaozizhenjun.uba.application.port.UserPermissionContextProvider;
import com.yaozizhenjun.uba.domain.permission.model.ResolvedRowFilter;
import com.yaozizhenjun.uba.domain.permission.model.RowPermissionDecision;
import com.yaozizhenjun.uba.domain.permission.model.RowPermissionResource;
import com.yaozizhenjun.uba.domain.permission.model.RowPermissionRule;
import com.yaozizhenjun.uba.domain.permission.model.RuleStatus;
import com.yaozizhenjun.uba.domain.permission.model.UserPermissionContext;
import com.yaozizhenjun.uba.domain.permission.repository.RowPermissionResourceRepository;
import com.yaozizhenjun.uba.domain.permission.repository.RowPermissionRuleRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

@Service
public class RowPermissionDecisionApplicationService {

    private final RowPermissionResourceRepository resourceRepository;
    private final RowPermissionRuleRepository ruleRepository;
    private final UserPermissionContextProvider userPermissionContextProvider;

    public RowPermissionDecisionApplicationService(RowPermissionResourceRepository resourceRepository,
                                                   RowPermissionRuleRepository ruleRepository,
                                                   UserPermissionContextProvider userPermissionContextProvider) {
        this.resourceRepository = resourceRepository;
        this.ruleRepository = ruleRepository;
        this.userPermissionContextProvider = userPermissionContextProvider;
    }

    @Transactional(readOnly = true)
    public RowPermissionDecision decide(String resourceId, String userId) {
        Optional<RowPermissionResource> optionalResource = resourceRepository.findByResourceId(resourceId);
        if (!optionalResource.isPresent() || !optionalResource.get().isEnabled()) {
            return new RowPermissionDecision(resourceId, 0L,
                    Collections.<Long>emptyList(), Collections.<ResolvedRowFilter>emptyList());
        }

        RowPermissionResource resource = optionalResource.get();
        UserPermissionContext userContext = userPermissionContextProvider.resolve(userId);
        List<Long> matchedRuleIds = new ArrayList<Long>();
        List<ResolvedRowFilter> resolvedFilters = new ArrayList<ResolvedRowFilter>();
        for (RowPermissionRule rule : ruleRepository.findByResourceIdAndStatus(resourceId, RuleStatus.ENABLED)) {
            if (!rule.appliesTo(userContext)) {
                continue;
            }
            matchedRuleIds.add(rule.getId());
            resolvedFilters.addAll(rule.resolveFilters(userContext));
        }
        return new RowPermissionDecision(
                resourceId,
                resource.getPolicyVersion(),
                matchedRuleIds,
                resolvedFilters
        );
    }
}
