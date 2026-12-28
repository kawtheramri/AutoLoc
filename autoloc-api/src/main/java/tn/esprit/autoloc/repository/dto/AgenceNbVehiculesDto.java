package tn.esprit.autoloc.repository.dto;

public record AgenceNbVehiculesDto(
        Long idAgence,
        String nom,
        Long nbVehicules
) {
}