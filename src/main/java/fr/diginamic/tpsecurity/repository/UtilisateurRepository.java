package fr.diginamic.tpsecurity.repository;

import fr.diginamic.tpsecurity.model.Utilisateur;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

/**
 * TP03 : accès aux utilisateurs en base pour UserDetailsService.
 */
public interface UtilisateurRepository extends JpaRepository<Utilisateur, Integer> {

    Optional<Utilisateur> findByUsername(String username);
}
