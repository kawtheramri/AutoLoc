package tn.esprit.autoloc.web.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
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
public class MaintenanceDto {

    private Long idMaintenance;

    @NotNull(message = "La date de début est obligatoire")
    @FutureOrPresent(message = "La date de début doit être dans le futur ou aujourd'hui")
    private LocalDate dateDebut;

    @NotNull(message = "La date de fin est obligatoire")
    @FutureOrPresent(message = "La date de fin doit être dans le futur ou aujourd'hui")
    private LocalDate dateFin;

    @NotBlank(message = "La description est obligatoire")
    @Size(max = 1000, message = "La description ne doit pas dépasser 1000 caractères")
    private String description;

    @Positive(message = "L'identifiant du véhicule doit être positif")
    private Long vehiculeId;
}
