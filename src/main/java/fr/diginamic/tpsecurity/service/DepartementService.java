package fr.diginamic.tpsecurity.service;

import fr.diginamic.tpsecurity.dto.DepartementDto;
import fr.diginamic.tpsecurity.dto.DepartementRequete;
import fr.diginamic.tpsecurity.model.Departement;
import fr.diginamic.tpsecurity.repository.DepartementRepository;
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
public class DepartementService {

    // TP04 : logger SLF4J, les logs partent dans le fichier logs/application.log
    private static final Logger LOG = LoggerFactory.getLogger(DepartementService.class);

    private final DepartementRepository departementRepository;

    public DepartementService(DepartementRepository departementRepository) {
        this.departementRepository = departementRepository;
    }

    public List<DepartementDto> extraire() {
        return departementRepository.findAll()
                .stream()
                .map(this::versDto)
                .toList();
    }

    public DepartementDto extraireParCode(String code) {
        Departement departement = departementRepository.findByCode(code)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,
                        "Département introuvable : " + code));
        return versDto(departement);
    }

    @Transactional
    public DepartementDto ajouter(DepartementRequete requete) {
        Departement departement = new Departement();
        departement.setCode(requete.code());
        departement.setNom(requete.nom());

        // TP04 : on signe l'ajout avec le username connecté et la date/heure courante
        departement.setUserMaj(SecurityUtils.usernameCourant());
        departement.setDateMaj(LocalDateTime.now());

        departementRepository.save(departement);
        LOG.info("Ajout du département {} - {} par {}",
                departement.getCode(), departement.getNom(), departement.getUserMaj());

        return versDto(departement);
    }

    @Transactional
    public DepartementDto modifier(String code, DepartementRequete requete) {
        Departement departement = departementRepository.findByCode(code)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,
                        "Département introuvable : " + code));

        departement.setNom(requete.nom());

        // TP04 : signature de la modification
        departement.setUserMaj(SecurityUtils.usernameCourant());
        departement.setDateMaj(LocalDateTime.now());

        departementRepository.save(departement);
        LOG.info("Modification du département {} - {} par {}",
                departement.getCode(), departement.getNom(), departement.getUserMaj());

        return versDto(departement);
    }

    @Transactional
    public void supprimer(String code) {
        Departement departement = departementRepository.findByCode(code)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,
                        "Département introuvable : " + code));

        // TP04 : une suppression ne laisse pas de trace en base, on la logue forcément
        LOG.info("Suppression du département {} - {} par {}",
                departement.getCode(), departement.getNom(), SecurityUtils.usernameCourant());

        departementRepository.delete(departement);
    }

    private DepartementDto versDto(Departement departement) {
        return new DepartementDto(departement.getId(), departement.getCode(), departement.getNom(),
                departement.getUserMaj(), departement.getDateMaj());
    }
}
