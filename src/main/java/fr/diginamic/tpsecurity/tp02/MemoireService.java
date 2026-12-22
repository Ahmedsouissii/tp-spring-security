package fr.diginamic.tpsecurity.tp02;

import fr.diginamic.tpsecurity.model.Role;
import fr.diginamic.tpsecurity.model.Utilisateur;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.HashMap;
import java.util.Map;

/**
 * TP02 : implémentation "mémoire" de UserDetailsService.
 *
 * Cette classe a servi pour le TP02 (utilisateurs déclarés en mémoire).
 * À partir du TP03, elle est remplacée par JpaUserDetailsService : Spring Security
 * ne supporte pas deux implémentations de UserDetailsService dans le même contexte,
 * même avec @Primary. La classe est donc conservée ici sans annotation @Service,
 * uniquement pour garder une trace de l'étape TP02.
 */
public class MemoireService implements UserDetailsService {

    private final PasswordEncoder encoder;
    private final Map<String, Utilisateur> utilisateurs = new HashMap<>();

    public MemoireService(PasswordEncoder encoder) {
        this.encoder = encoder;

        // TP02 : deux utilisateurs en mémoire, un profil USER et un profil ADMIN
        utilisateurs.put("gdupont",
                new Utilisateur("gdupont", encoder.encode("user1234"), new Role("ROLE_USER")));
        utilisateurs.put("aduval",
                new Utilisateur("aduval", encoder.encode("admin1234"), new Role("ROLE_ADMIN")));
    }

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        Utilisateur utilisateur = utilisateurs.get(username);
        if (utilisateur == null) {
            throw new UsernameNotFoundException("Utilisateur inconnu : " + username);
        }
        return utilisateur;
    }
}
