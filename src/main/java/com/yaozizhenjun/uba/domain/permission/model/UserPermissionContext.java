package com.yaozizhenjun.uba.domain.permission.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class UserPermissionContext {

    private final String userId;
    private final String userName;
    private final List<String> departmentIds;
    private final Map<String, List<String>> attributes;

    public UserPermissionContext(String userId,
                                 String userName,
                                 List<String> departmentIds,
                                 Map<String, List<String>> attributes) {
        this.userId = requireText(userId, "User ID is required");
        this.userName = userName;
        this.departmentIds = departmentIds == null
                ? Collections.<String>emptyList()
                : Collections.unmodifiableList(new ArrayList<String>(departmentIds));
        this.attributes = immutableAttributes(attributes);
    }

    public List<String> resolveAttribute(String attributeName, String fallbackValue) {
        List<String> values = attributes.get(attributeName);
        if (values == null || values.isEmpty()) {
            return Collections.singletonList(fallbackValue);
        }
        List<String> nonBlankValues = new ArrayList<String>();
        for (String value : values) {
            if (value != null && !value.trim().isEmpty()) {
                nonBlankValues.add(value);
            }
        }
        return nonBlankValues.isEmpty()
                ? Collections.singletonList(fallbackValue)
                : Collections.unmodifiableList(nonBlankValues);
    }

    public String getUserId() {
        return userId;
    }

    public String getUserName() {
        return userName;
    }

    public List<String> getDepartmentIds() {
        return departmentIds;
    }

    public Map<String, List<String>> getAttributes() {
        return attributes;
    }

    private Map<String, List<String>> immutableAttributes(Map<String, List<String>> source) {
        if (source == null) {
            return Collections.emptyMap();
        }
        Map<String, List<String>> copy = new LinkedHashMap<String, List<String>>();
        for (Map.Entry<String, List<String>> entry : source.entrySet()) {
            List<String> values = entry.getValue() == null
                    ? Collections.<String>emptyList()
                    : Collections.unmodifiableList(new ArrayList<String>(entry.getValue()));
            copy.put(entry.getKey(), values);
        }
        return Collections.unmodifiableMap(copy);
    }

    private static String requireText(String value, String message) {
        if (value == null || value.trim().isEmpty()) {
            throw new IllegalArgumentException(message);
        }
        return value;
    }
}
