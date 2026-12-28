package tn.esprit.autoloc.repository.dto;

public record AgenceNbEmployesDto(
        Long idAgence,
        String nom,
        int effectif,
        Long nbEmployes
) {
}
