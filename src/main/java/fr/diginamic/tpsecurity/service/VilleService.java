package fr.diginamic.tpsecurity.service;

import fr.diginamic.tpsecurity.dto.VilleDto;
import fr.diginamic.tpsecurity.dto.VilleRequete;
import fr.diginamic.tpsecurity.model.Departement;
import fr.diginamic.tpsecurity.model.Ville;
import fr.diginamic.tpsecurity.repository.DepartementRepository;
import fr.diginamic.tpsecurity.repository.VilleRepository;
import fr.diginamic.tpsecurity.security.SecurityUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class VilleService {

    // TP04 : logger SLF4J, les logs partent dans le fichier logs/application.log
    private static final Logger LOG = LoggerFactory.getLogger(VilleService.class);

    private final VilleRepository villeRepository;
    private final DepartementRepository departementRepository;

    public VilleService(VilleRepository villeRepository, DepartementRepository departementRepository) {
        this.villeRepository = villeRepository;
        this.departementRepository = departementRepository;
    }

    public List<VilleDto> extraire() {
        return villeRepository.findAllByOrderByNomAsc()
                .stream()
                .map(this::versDto)
                .toList();
    }

    public VilleDto extraireParId(Integer id) {
        Ville ville = villeRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Ville introuvable : " + id));
        return versDto(ville);
    }

    @Transactional
    public VilleDto ajouter(VilleRequete requete) {
        Departement departement = departementRepository.findByCode(requete.codeDepartement())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,
                        "Département introuvable : " + requete.codeDepartement()));

        Ville ville = new Ville();
        ville.setNom(requete.nom());
        ville.setDepartement(departement);

        // TP04 : on signe l'ajout avec le username connecté et la date/heure courante
        ville.setUserMaj(SecurityUtils.usernameCourant());
        ville.setDateMaj(LocalDateTime.now());

        villeRepository.save(ville);
        LOG.info("Ajout de la ville {} (département {}) par {}",
                ville.getNom(), departement.getCode(), ville.getUserMaj());

        return versDto(ville);
    }

    @Transactional
    public VilleDto modifier(Integer id, VilleRequete requete) {
        Ville ville = villeRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Ville introuvable : " + id));

        Departement departement = departementRepository.findByCode(requete.codeDepartement())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,
                        "Département introuvable : " + requete.codeDepartement()));

        ville.setNom(requete.nom());
        ville.setDepartement(departement);

        // TP04 : signature de la modification
        ville.setUserMaj(SecurityUtils.usernameCourant());
        ville.setDateMaj(LocalDateTime.now());

        villeRepository.save(ville);
        LOG.info("Modification de la ville {} (id={}) par {}",
                ville.getNom(), ville.getId(), ville.getUserMaj());

        return versDto(ville);
    }

    @Transactional
    public void supprimer(Integer id) {
        Ville ville = villeRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Ville introuvable : " + id));

        // TP04 : une suppression ne laisse pas de trace en base, on la logue forcément
        LOG.info("Suppression de la ville {} (id={}) par {}",
                ville.getNom(), ville.getId(), SecurityUtils.usernameCourant());

        villeRepository.delete(ville);
    }

    private VilleDto versDto(Ville ville) {
        String codeDepartement = ville.getDepartement() != null ? ville.getDepartement().getCode() : null;
        return new VilleDto(ville.getId(), ville.getNom(), codeDepartement,
                ville.getUserMaj(), ville.getDateMaj());
    }
}
