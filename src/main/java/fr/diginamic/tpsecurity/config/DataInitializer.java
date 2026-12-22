package fr.diginamic.tpsecurity.config;

import fr.diginamic.tpsecurity.model.Departement;
import fr.diginamic.tpsecurity.model.Role;
import fr.diginamic.tpsecurity.model.Utilisateur;
import fr.diginamic.tpsecurity.model.Ville;
import fr.diginamic.tpsecurity.repository.DepartementRepository;
import fr.diginamic.tpsecurity.repository.UtilisateurRepository;
import fr.diginamic.tpsecurity.repository.VilleRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;

/**
 * TP03 : insère en base 2 utilisateurs avec un mot de passe hashé BCrypt.
 * TP04 : les données de départ sont signées (userMaj / dateMaj).
 * Les données sont créées uniquement si la base est vide.
 */
@Component
public class DataInitializer implements ApplicationRunner {

    private static final Logger LOG = LoggerFactory.getLogger(DataInitializer.class);

    private final UtilisateurRepository utilisateurRepository;
    private final DepartementRepository departementRepository;
    private final VilleRepository villeRepository;
    private final PasswordEncoder passwordEncoder;

    public DataInitializer(UtilisateurRepository utilisateurRepository,
                           DepartementRepository departementRepository,
                           VilleRepository villeRepository,
                           PasswordEncoder passwordEncoder) {
        this.utilisateurRepository = utilisateurRepository;
        this.departementRepository = departementRepository;
        this.villeRepository = villeRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(ApplicationArguments args) {
        if (utilisateurRepository.count() == 0) {
            // TP03 : mots de passe encodés avec BCrypt avant insertion
            Utilisateur user = new Utilisateur("gdupont",
                    passwordEncoder.encode("user1234"), new Role("ROLE_USER"));
            Utilisateur admin = new Utilisateur("aduval",
                    passwordEncoder.encode("admin1234"), new Role("ROLE_ADMIN"));

            utilisateurRepository.save(user);
            utilisateurRepository.save(admin);
            LOG.info("Initialisation : 2 utilisateurs créés (gdupont / ROLE_USER, aduval / ROLE_ADMIN)");
        }

        if (departementRepository.count() == 0) {
            Departement herault = new Departement("34", "Hérault");
            herault.setUserMaj("init");
            herault.setDateMaj(LocalDateTime.now());
            departementRepository.save(herault);

            Departement paris = new Departement("75", "Paris");
            paris.setUserMaj("init");
            paris.setDateMaj(LocalDateTime.now());
            departementRepository.save(paris);

            Ville montpellier = new Ville("Montpellier", herault);
            montpellier.setUserMaj("init");
            montpellier.setDateMaj(LocalDateTime.now());
            villeRepository.save(montpellier);

            Ville sete = new Ville("Sète", herault);
            sete.setUserMaj("init");
            sete.setDateMaj(LocalDateTime.now());
            villeRepository.save(sete);

            Ville parisVille = new Ville("Paris", paris);
            parisVille.setUserMaj("init");
            parisVille.setDateMaj(LocalDateTime.now());
            villeRepository.save(parisVille);

            LOG.info("Initialisation : 2 départements et 3 villes créés");
        }
    }
}
