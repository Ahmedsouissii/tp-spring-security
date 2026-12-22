package fr.diginamic.tpsecurity.web;

import fr.diginamic.tpsecurity.dto.VilleDto;
import fr.diginamic.tpsecurity.dto.VilleRequete;
import fr.diginamic.tpsecurity.service.VilleService;
import org.springframework.security.access.annotation.Secured;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/villes")
public class VilleController {

    private final VilleService villeService;

    public VilleController(VilleService villeService) {
        this.villeService = villeService;
    }

    // TP06 : lecture autorisée aux rôles USER et ADMIN
    @Secured({"ROLE_USER", "ROLE_ADMIN"})
    @GetMapping
    public List<VilleDto> extraire() {
        return villeService.extraire();
    }

    @Secured({"ROLE_USER", "ROLE_ADMIN"})
    @GetMapping("/{id}")
    public VilleDto extraireParId(@PathVariable Integer id) {
        return villeService.extraireParId(id);
    }

    // TP06 : écriture réservée au rôle ADMIN
    @Secured("ROLE_ADMIN")
    @PostMapping
    public VilleDto ajouter(@RequestBody VilleRequete requete) {
        return villeService.ajouter(requete);
    }

    @Secured("ROLE_ADMIN")
    @PutMapping("/{id}")
    public VilleDto modifier(@PathVariable Integer id, @RequestBody VilleRequete requete) {
        return villeService.modifier(id, requete);
    }

    @Secured("ROLE_ADMIN")
    @DeleteMapping("/{id}")
    public void supprimer(@PathVariable Integer id) {
        villeService.supprimer(id);
    }
}
