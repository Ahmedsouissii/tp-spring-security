package fr.diginamic.tpsecurity.web;

import fr.diginamic.tpsecurity.dto.LoginRequest;
import fr.diginamic.tpsecurity.security.JwtUtil;
import org.springframework.http.HttpStatus;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.AuthenticationException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

/**
 * TP09 : vérifie le couple username/password puis renvoie un token JWT.
 */
@RestController
public class LoginController {

    private final AuthenticationConfiguration config;
    private final JwtUtil jwtUtil;

    public LoginController(AuthenticationConfiguration config, JwtUtil jwtUtil) {
        this.config = config;
        this.jwtUtil = jwtUtil;
    }

    @PostMapping("/login")
    public String login(@RequestBody LoginRequest req) throws Exception {

        // Déclenche la vérification du mot de passe avec UserDetailsService
        config.getAuthenticationManager()
                .authenticate(new UsernamePasswordAuthenticationToken(req.getUsername(), req.getPassword()));

        // Retourne un JWT
        return jwtUtil.generateToken(req.getUsername());
    }

    @ExceptionHandler(AuthenticationException.class)
    @ResponseStatus(HttpStatus.UNAUTHORIZED)
    public String identifiantsInvalides() {
        return "Identifiants invalides";
    }
}
