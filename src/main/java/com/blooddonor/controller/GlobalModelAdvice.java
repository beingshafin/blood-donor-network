package com.blooddonor.controller;

import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;

/** Makes the logged-in email/role available to the shared navbar on every page. */
@ControllerAdvice
public class GlobalModelAdvice {

    @ModelAttribute("currentEmail")
    public String currentEmail(Authentication auth) {
        return (auth != null && auth.isAuthenticated()
                && !"anonymousUser".equals(auth.getName())) ? auth.getName() : null;
    }

    @ModelAttribute("currentRole")
    public String currentRole(Authentication auth) {
        if (auth == null) return null;
        return auth.getAuthorities().stream().findFirst()
                .map(a -> a.getAuthority().replace("ROLE_", "")).orElse(null);
    }
}
