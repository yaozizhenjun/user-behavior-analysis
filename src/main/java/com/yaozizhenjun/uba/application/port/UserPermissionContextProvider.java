package com.yaozizhenjun.uba.application.port;

import com.yaozizhenjun.uba.domain.permission.model.UserPermissionContext;

public interface UserPermissionContextProvider {

    UserPermissionContext resolve(String userId);
}
