package fr.diginamic.tpsecurity.security;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

/**
 * TP04 : récupère le username de l'utilisateur connecté depuis le SecurityContext.
 */
public final class SecurityUtils {

    private SecurityUtils() {
    }

    public static String usernameCourant() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !authentication.isAuthenticated()) {
            return "anonyme";
        }
        return authentication.getName();
    }
}
