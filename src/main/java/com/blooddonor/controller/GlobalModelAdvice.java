package com.blooddonor.controller;

import com.blooddonor.entity.User;
import com.blooddonor.repository.UserRepository;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;

/** Makes the logged-in email/role/name/initials available to the shared navbar on every page. */
@ControllerAdvice
public class GlobalModelAdvice {

    private final UserRepository users;

    public GlobalModelAdvice(UserRepository users) {
        this.users = users;
    }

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

    @ModelAttribute("currentName")
    public String currentName(Authentication auth) {
        String email = currentEmail(auth);
        if (email == null) return null;
        return users.findByEmail(email).map(User::getName).orElse(email);
    }

    @ModelAttribute("currentInitials")
    public String currentInitials(Authentication auth) {
        String name = currentName(auth);
        if (name == null || name.isBlank()) return "?";
        String[] parts = name.trim().split("\\s+");
        if (parts.length == 1) {
            return parts[0].substring(0, Math.min(2, parts[0].length())).toUpperCase();
        }
        return ("" + parts[0].charAt(0) + parts[1].charAt(0)).toUpperCase();
    }
}
