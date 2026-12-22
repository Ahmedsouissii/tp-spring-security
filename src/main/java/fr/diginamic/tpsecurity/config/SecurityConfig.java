package fr.diginamic.tpsecurity.config;

import fr.diginamic.tpsecurity.security.JwtAuthenticationFilter;
import jakarta.servlet.DispatcherType;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import java.util.List;

/**
 * Configuration Spring Security du projet.
 *
 * TP01 : première SecurityFilterChain (HTTP Basic + règles d'accès).
 * TP06 : activation de @Secured sur les contrôleurs.
 * TP07 : déclaration de la Content Security Policy.
 * TP08 : configuration CORS pour le front http://localhost:4200.
 * TP09 : passage en stateless avec JWT (remplace HTTP Basic).
 */
@Configuration
@EnableMethodSecurity(securedEnabled = true) // TP06 : active @Secured
public class SecurityConfig {

    /**
     * TP02 : encoder BCrypt pour hasher les mots de passe.
     */
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    /**
     * TP08 : autorise le front servi sur http://localhost:4200 à appeler l'API.
     */
    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration config = new CorsConfiguration();

        // Origine autorisée (front lancé avec npx http-server -p 4200)
        config.setAllowedOrigins(List.of("http://localhost:4200"));

        // Toutes les méthodes HTTP
        config.setAllowedMethods(List.of("GET", "POST", "PUT", "DELETE", "PATCH", "OPTIONS"));

        // Tous les headers utiles (Authorization, Content-Type, etc.)
        config.setAllowedHeaders(List.of("*"));

        // Autorise l'envoi du header Authorization / des cookies
        config.setAllowCredentials(true);

        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", config);
        return source;
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http, JwtAuthenticationFilter jwtFilter)
            throws Exception {

        // TP07 : Content Security Policy (liste blanche des ressources chargées par le front)
        String csp = "script-src 'self' https://cdn.jsdelivr.net;"
                + "style-src 'self' 'unsafe-inline' https://cdn.jsdelivr.net https://cdnjs.cloudflare.com;"
                + "img-src 'self' data:;"
                + "font-src 'self' https://cdnjs.cloudflare.com";

        http
                // TP01/TP09 : API sans cookie de session, protection CSRF désactivée
                .csrf(csrf -> csrf.disable())

                // TP08 : active la configuration CORS définie plus haut
                .cors(Customizer.withDefaults())

                // TP07 : ajoute le header Content-Security-Policy
                .headers(headers -> headers.contentSecurityPolicy(c -> c.policyDirectives(csp)))

                // TP09 : plus de session HTTP côté serveur (API stateless)
                .sessionManagement(sm -> sm.sessionCreationPolicy(SessionCreationPolicy.STATELESS))

                // TP06 : toutes les routes demandent une authentification,
                // les droits fins sont gérés par @Secured dans les contrôleurs
                .authorizeHttpRequests(auth -> auth
                        // Laisse passer le dispatch interne vers /error pour conserver les vrais codes 401/403
                        .dispatcherTypeMatchers(DispatcherType.ERROR).permitAll()
                        // TP09 : /login doit rester accessible pour obtenir un JWT
                        .requestMatchers("/login").permitAll()
                        // TP08 : les requêtes preflight OPTIONS envoyées par le navigateur
                        .requestMatchers(HttpMethod.OPTIONS, "/**").permitAll()
                        .anyRequest().authenticated()
                )

                // TP09 : enregistre notre filtre JWT avant le filtre standard Spring
                .addFilterBefore(jwtFilter, UsernamePasswordAuthenticationFilter.class)

                // Sans JWT valide, on renvoie 401 (non authentifié) et non 403
                .exceptionHandling(ex -> ex.authenticationEntryPoint((request, response, authException) ->
                        response.sendError(HttpServletResponse.SC_UNAUTHORIZED, "Non authentifié")));

        // Note TP01 à TP08 : la chaîne utilisait http.httpBasic(Customizer.withDefaults())
        // et les sessions HTTP (cookie JSESSIONID). Le mécanisme est remplacé par le JWT au TP09.

        return http.build();
    }
}
