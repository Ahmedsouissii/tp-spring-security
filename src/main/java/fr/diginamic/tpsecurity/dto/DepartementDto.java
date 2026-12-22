package fr.diginamic.tpsecurity.dto;

import java.time.LocalDateTime;

public record DepartementDto(
        Integer id,
        String code,
        String nom,
        String userMaj,
        LocalDateTime dateMaj
) {
}
