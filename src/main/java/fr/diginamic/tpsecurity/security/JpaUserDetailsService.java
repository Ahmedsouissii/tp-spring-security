package fr.diginamic.tpsecurity.security;

import fr.diginamic.tpsecurity.model.Utilisateur;
import fr.diginamic.tpsecurity.repository.UtilisateurRepository;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

/**
 * TP03 : implémentation base de données de UserDetailsService.
 *
 * C'est la seule implémentation active de UserDetailsService dans le projet :
 * la version mémoire du TP02 (classe tp02.MemoireService) n'est plus déclarée comme bean.
 */
@Service
public class JpaUserDetailsService implements UserDetailsService {

    private final UtilisateurRepository utilisateurRepository;

    public JpaUserDetailsService(UtilisateurRepository utilisateurRepository) {
        this.utilisateurRepository = utilisateurRepository;
    }

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        Utilisateur utilisateur = utilisateurRepository.findByUsername(username)
                .orElseThrow(() -> new UsernameNotFoundException("Utilisateur inconnu : " + username));
        return utilisateur;
    }
}
