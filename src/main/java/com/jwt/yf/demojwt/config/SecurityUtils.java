package com.jwt.yf.demojwt.config;

import com.jwt.yf.demojwt.entities.User;
import com.jwt.yf.demojwt.model.UserPrincipal;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

import java.util.Objects;

@Component("securityUtils")
public class SecurityUtils {

    public boolean isSelf(Integer id) {
        Authentication a = SecurityContextHolder.getContext().getAuthentication();
        if (a == null || !a.isAuthenticated()) return false;

        Object principal = a.getPrincipal();

        // Caso 1: tu wrapper UserPrincipal (lo más común en tu app)
        if (principal instanceof UserPrincipal up && up.getUser() != null) {
            return Objects.equals(up.getUser().getId(), id);
        }
        // Caso 2: por si en algún flujo llegara el entity User
        if (principal instanceof User u) {
            return Objects.equals(u.getId(), id);
        }
        return false;
    }
}
