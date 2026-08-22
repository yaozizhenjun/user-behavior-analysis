package com.yaozizhenjun.uba;

import com.yaozizhenjun.uba.application.port.UserPermissionContextProvider;
import com.yaozizhenjun.uba.shared.exception.PermissionContextUnavailableException;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import static org.assertj.core.api.Assertions.assertThatThrownBy;

@SpringBootTest
class UserBehaviorAnalysisApplicationTests {

    @Autowired
    private UserPermissionContextProvider userPermissionContextProvider;

    @Test
    void contextLoads() {
    }

    @Test
    void defaultPermissionContextProviderFailsClosed() {
        assertThatThrownBy(() -> userPermissionContextProvider.resolve("U001"))
                .isInstanceOf(PermissionContextUnavailableException.class)
                .hasMessageContaining("trusted user permission context provider");
    }
}
