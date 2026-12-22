package fr.diginamic.tpsecurity.repository;

import fr.diginamic.tpsecurity.model.Departement;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface DepartementRepository extends JpaRepository<Departement, Integer> {

    Optional<Departement> findByCode(String code);
}
