package com.yaozizhenjun.uba.interfaces.rest;

import com.yaozizhenjun.uba.application.permission.RowPermissionAdminApplicationService;
import com.yaozizhenjun.uba.application.permission.RowPermissionDecisionApplicationService;
import com.yaozizhenjun.uba.application.permission.dto.RowPermissionDtos;
import com.yaozizhenjun.uba.domain.permission.model.RowPermissionDecision;
import com.yaozizhenjun.uba.domain.permission.model.RuleStatus;
import com.yaozizhenjun.uba.domain.permission.model.UserPermissionContext;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import javax.validation.Valid;
import java.util.List;

@RestController
@RequestMapping("/api/row-permission")
public class RowPermissionController {

    private final RowPermissionAdminApplicationService adminService;
    private final RowPermissionDecisionApplicationService decisionService;

    public RowPermissionController(RowPermissionAdminApplicationService adminService,
                                   RowPermissionDecisionApplicationService decisionService) {
        this.adminService = adminService;
        this.decisionService = decisionService;
    }

    @GetMapping("/resources")
    public List<RowPermissionDtos.ResourceView> listResources() {
        return adminService.listResources();
    }

    @PostMapping("/resources")
    public RowPermissionDtos.ResourceView createResource(
            @Valid @RequestBody RowPermissionDtos.ResourceCreateRequest request) {
        return adminService.createResource(request);
    }

    @DeleteMapping("/resources/{resourceId}")
    public void deleteResource(@PathVariable String resourceId) {
        adminService.deleteResource(resourceId);
    }

    @GetMapping("/resources/{resourceId}/rules")
    public List<RowPermissionDtos.RuleView> listRules(@PathVariable String resourceId) {
        return adminService.listRules(resourceId);
    }

    @PostMapping("/resources/{resourceId}/rules")
    public RowPermissionDtos.RuleView createRule(
            @PathVariable String resourceId,
            @Valid @RequestBody RowPermissionDtos.RuleCreateRequest request) {
        return adminService.createRule(resourceId, request);
    }

    @PutMapping("/rules/{ruleId}")
    public RowPermissionDtos.RuleView updateRule(
            @PathVariable Long ruleId,
            @Valid @RequestBody RowPermissionDtos.RuleUpdateRequest request) {
        return adminService.updateRule(ruleId, request);
    }

    @PatchMapping("/rules/{ruleId}/status")
    public RowPermissionDtos.RuleView updateStatus(
            @PathVariable Long ruleId,
            @RequestParam RuleStatus status) {
        return adminService.updateStatus(ruleId, status);
    }

    @DeleteMapping("/rules/{ruleId}")
    public void deleteRule(@PathVariable Long ruleId) {
        adminService.deleteRule(ruleId);
    }

    @PostMapping("/decisions")
    public RowPermissionDtos.DecisionResponse decide(
            @Valid @RequestBody RowPermissionDtos.DecisionRequest request) {
        UserPermissionContext userContext = new UserPermissionContext(
                request.user.userId,
                request.user.userName,
                request.user.departmentIds,
                request.user.attributes
        );
        RowPermissionDecision decision = decisionService.decide(request.resourceId, userContext);
        return toResponse(decision, userContext);
    }

    private RowPermissionDtos.DecisionResponse toResponse(RowPermissionDecision decision,
                                                          UserPermissionContext userContext) {
        RowPermissionDtos.DecisionResponse response = new RowPermissionDtos.DecisionResponse();
        response.resourceId = decision.getResourceId();
        response.userId = userContext.getUserId();
        response.matched = decision.isMatched();
        response.matchedRuleIds.addAll(decision.getMatchedRuleIds());
        response.policyVersion = decision.getPolicyVersion();
        response.fingerprint = decision.getFingerprint();
        decision.getFilters().forEach(filter -> {
            RowPermissionDtos.ResolvedFilterView view = new RowPermissionDtos.ResolvedFilterView();
            view.fieldName = filter.getFieldName();
            view.operator = filter.getOperator();
            view.values.addAll(filter.getValues());
            response.filters.add(view);
        });
        return response;
    }
}
