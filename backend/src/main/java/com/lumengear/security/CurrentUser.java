package com.lumengear.security;

import com.lumengear.domain.Role;
import com.lumengear.support.BusinessException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

public final class CurrentUser {

    private CurrentUser() {
    }

    public static UserPrincipal require() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !(authentication.getPrincipal() instanceof UserPrincipal principal)) {
            throw BusinessException.unauthorized("请先登录");
        }
        return principal;
    }

    public static boolean isBorrower() {
        return require().getRole() == Role.BORROWER;
    }
}
