package fr.diginamic.tpsecurity.web;

import fr.diginamic.tpsecurity.dto.DepartementDto;
import fr.diginamic.tpsecurity.dto.DepartementRequete;
import fr.diginamic.tpsecurity.service.DepartementService;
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
@RequestMapping("/departements")
public class DepartementController {

    private final DepartementService departementService;

    public DepartementController(DepartementService departementService) {
        this.departementService = departementService;
    }

    // TP06 : lecture autorisée aux rôles USER et ADMIN
    @Secured({"ROLE_USER", "ROLE_ADMIN"})
    @GetMapping
    public List<DepartementDto> extraire() {
        return departementService.extraire();
    }

    @Secured({"ROLE_USER", "ROLE_ADMIN"})
    @GetMapping("/{code}")
    public DepartementDto extraireParCode(@PathVariable String code) {
        return departementService.extraireParCode(code);
    }

    // TP06 : écriture réservée au rôle ADMIN
    @Secured("ROLE_ADMIN")
    @PostMapping
    public DepartementDto ajouter(@RequestBody DepartementRequete requete) {
        return departementService.ajouter(requete);
    }

    @Secured("ROLE_ADMIN")
    @PutMapping("/{code}")
    public DepartementDto modifier(@PathVariable String code, @RequestBody DepartementRequete requete) {
        return departementService.modifier(code, requete);
    }

    @Secured("ROLE_ADMIN")
    @DeleteMapping("/{code}")
    public void supprimer(@PathVariable String code) {
        departementService.supprimer(code);
    }
}
