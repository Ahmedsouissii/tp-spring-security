package fr.diginamic.tpsecurity.repository;

import fr.diginamic.tpsecurity.model.Ville;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface VilleRepository extends JpaRepository<Ville, Integer> {

    List<Ville> findAllByOrderByNomAsc();
}
