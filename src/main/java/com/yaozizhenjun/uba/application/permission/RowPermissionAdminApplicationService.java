package com.yaozizhenjun.uba.application.permission;

import com.yaozizhenjun.uba.application.permission.dto.RowPermissionDtos;
import com.yaozizhenjun.uba.domain.permission.model.RowPermissionResource;
import com.yaozizhenjun.uba.domain.permission.model.RowPermissionRule;
import com.yaozizhenjun.uba.domain.permission.model.RuleStatus;
import com.yaozizhenjun.uba.domain.permission.repository.RowPermissionResourceRepository;
import com.yaozizhenjun.uba.domain.permission.repository.RowPermissionRuleRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.ArrayList;
import java.util.List;

@Service
@Transactional
public class RowPermissionAdminApplicationService {

    private final RowPermissionResourceRepository resourceRepository;
    private final RowPermissionRuleRepository ruleRepository;

    public RowPermissionAdminApplicationService(RowPermissionResourceRepository resourceRepository,
                                                RowPermissionRuleRepository ruleRepository) {
        this.resourceRepository = resourceRepository;
        this.ruleRepository = ruleRepository;
    }

    @Transactional(readOnly = true)
    public List<RowPermissionDtos.ResourceView> listResources() {
        List<RowPermissionDtos.ResourceView> views = new ArrayList<RowPermissionDtos.ResourceView>();
        for (RowPermissionResource resource : resourceRepository.findAllOrderByCreatedAtDesc()) {
            views.add(RowPermissionAssembler.toResourceView(resource));
        }
        return views;
    }

    public RowPermissionDtos.ResourceView createResource(RowPermissionDtos.ResourceCreateRequest request) {
        if (resourceRepository.existsByResourceId(request.resourceId)) {
            throw new IllegalArgumentException("Resource ID already exists: " + request.resourceId);
        }
        RowPermissionResource resource = RowPermissionResource.create(
                request.resourceId,
                request.resourceName,
                request.resourceType
        );
        return RowPermissionAssembler.toResourceView(resourceRepository.save(resource));
    }

    public void deleteResource(String resourceId) {
        RowPermissionResource resource = findResource(resourceId);
        ruleRepository.deleteByResourceId(resourceId);
        resourceRepository.delete(resource);
    }

    @Transactional(readOnly = true)
    public List<RowPermissionDtos.RuleView> listRules(String resourceId) {
        findResource(resourceId);
        List<RowPermissionDtos.RuleView> views = new ArrayList<RowPermissionDtos.RuleView>();
        for (RowPermissionRule rule : ruleRepository.findByResourceIdOrderByCreatedAtDesc(resourceId)) {
            views.add(RowPermissionAssembler.toRuleView(rule));
        }
        return views;
    }

    public RowPermissionDtos.RuleView createRule(String resourceId, RowPermissionDtos.RuleCreateRequest request) {
        RowPermissionResource resource = findResource(resourceId);
        RowPermissionRule saved = ruleRepository.save(RowPermissionRule.create(
                resourceId,
                request.ruleName,
                request.ruleDescription,
                RowPermissionAssembler.toSubjects(request.subjects),
                RowPermissionAssembler.toFilterExpressions(request.filterConditions),
                request.status
        ));
        refreshResourcePolicy(resource);
        return RowPermissionAssembler.toRuleView(saved);
    }

    public RowPermissionDtos.RuleView updateRule(Long ruleId, RowPermissionDtos.RuleUpdateRequest request) {
        RowPermissionRule rule = findRule(ruleId);
        rule.update(
                request.ruleName,
                request.ruleDescription,
                RowPermissionAssembler.toSubjects(request.subjects),
                RowPermissionAssembler.toFilterExpressions(request.filterConditions),
                request.status
        );
        RowPermissionRule saved = ruleRepository.save(rule);
        refreshResourcePolicy(findResource(rule.getResourceId()));
        return RowPermissionAssembler.toRuleView(saved);
    }

    public RowPermissionDtos.RuleView updateStatus(Long ruleId, RuleStatus status) {
        RowPermissionRule rule = findRule(ruleId);
        rule.changeStatus(status);
        RowPermissionRule saved = ruleRepository.save(rule);
        refreshResourcePolicy(findResource(rule.getResourceId()));
        return RowPermissionAssembler.toRuleView(saved);
    }

    public void deleteRule(Long ruleId) {
        RowPermissionRule rule = findRule(ruleId);
        RowPermissionResource resource = findResource(rule.getResourceId());
        ruleRepository.delete(rule);
        refreshResourcePolicy(resource);
    }

    private RowPermissionResource findResource(String resourceId) {
        if (!StringUtils.hasText(resourceId)) {
            throw new IllegalArgumentException("Resource ID is required");
        }
        return resourceRepository.findByResourceId(resourceId)
                .orElseThrow(() -> new IllegalArgumentException("Row permission resource not found: " + resourceId));
    }

    private RowPermissionRule findRule(Long ruleId) {
        return ruleRepository.findById(ruleId)
                .orElseThrow(() -> new IllegalArgumentException("Row permission rule not found: " + ruleId));
    }

    private void refreshResourcePolicy(RowPermissionResource resource) {
        resource.refreshRuleCount(ruleRepository.countByResourceId(resource.getResourceId()));
        resource.bumpPolicyVersion();
        resourceRepository.save(resource);
    }
}
