package com.yaozizhenjun.uba.domain.permission.model;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

public class RowPermissionDecision {

    private final String resourceId;
    private final long policyVersion;
    private final List<Long> matchedRuleIds;
    private final List<ResolvedRowFilter> filters;
    private final String fingerprint;

    public RowPermissionDecision(String resourceId,
                                 long policyVersion,
                                 List<Long> matchedRuleIds,
                                 List<ResolvedRowFilter> filters) {
        this.resourceId = resourceId;
        this.policyVersion = policyVersion;
        this.matchedRuleIds = immutableSortedIds(matchedRuleIds);
        this.filters = filters == null
                ? Collections.<ResolvedRowFilter>emptyList()
                : Collections.unmodifiableList(new ArrayList<ResolvedRowFilter>(filters));
        this.fingerprint = hash(canonicalValue());
    }

    public boolean isMatched() {
        return !matchedRuleIds.isEmpty();
    }

    public String getResourceId() {
        return resourceId;
    }

    public long getPolicyVersion() {
        return policyVersion;
    }

    public List<Long> getMatchedRuleIds() {
        return matchedRuleIds;
    }

    public List<ResolvedRowFilter> getFilters() {
        return filters;
    }

    public String getFingerprint() {
        return fingerprint;
    }

    private List<Long> immutableSortedIds(List<Long> ids) {
        List<Long> sorted = ids == null ? new ArrayList<Long>() : new ArrayList<Long>(ids);
        Collections.sort(sorted);
        return Collections.unmodifiableList(sorted);
    }

    private String canonicalValue() {
        List<String> filterValues = new ArrayList<String>();
        for (ResolvedRowFilter filter : filters) {
            if (filter.isAlwaysFalse()) {
                filterValues.add("ALWAYS_FALSE");
                continue;
            }
            List<String> values = new ArrayList<String>(filter.getValues());
            Collections.sort(values);
            filterValues.add(filter.getFieldName() + ":" + filter.getOperator() + ":" + values);
        }
        Collections.sort(filterValues, Comparator.naturalOrder());
        return resourceId + "|" + policyVersion + "|" + matchedRuleIds + "|" + filterValues;
    }

    private String hash(String value) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] bytes = digest.digest(value.getBytes(StandardCharsets.UTF_8));
            StringBuilder hex = new StringBuilder();
            for (byte item : bytes) {
                hex.append(String.format("%02x", item & 0xff));
            }
            return hex.toString();
        } catch (NoSuchAlgorithmException exception) {
            throw new IllegalStateException("SHA-256 is unavailable", exception);
        }
    }
}
