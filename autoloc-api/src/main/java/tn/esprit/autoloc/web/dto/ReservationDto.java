package tn.esprit.autoloc.web.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.FutureOrPresent;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import tn.esprit.autoloc.web.validation.DatesCoherentes;

@Data
@NoArgsConstructor
@AllArgsConstructor
@DatesCoherentes
public class ReservationDto {

    private Long idReservation;

    @NotNull(message = "La date de début est obligatoire")
    @FutureOrPresent(message = "La date de début doit être dans le futur ou aujourd'hui")
    private LocalDate dateDebut;

    @NotNull(message = "La date de fin est obligatoire")
    @FutureOrPresent(message = "La date de fin doit être dans le futur ou aujourd'hui")
    private LocalDate dateFin;

    @NotNull(message = "Le statut est obligatoire")
    private tn.esprit.autoloc.domain.StatutReservation statut;

    @NotNull(message = "L'identifiant du véhicule est obligatoire")
    @Positive(message = "L'identifiant du véhicule doit être positif")
    private Long vehiculeId;

    @NotNull(message = "L'identifiant du client est obligatoire")
    @Positive(message = "L'identifiant du client doit être positif")
    private Long clientId;

    @Positive(message = "L'identifiant du contrat doit être positif")
    private Long contratId;
}
