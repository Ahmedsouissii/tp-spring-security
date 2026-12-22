package fr.diginamic.tpsecurity.dto;

import java.time.LocalDateTime;

public record VilleDto(
        Integer id,
        String nom,
        String codeDepartement,
        String userMaj,
        LocalDateTime dateMaj
) {
}
