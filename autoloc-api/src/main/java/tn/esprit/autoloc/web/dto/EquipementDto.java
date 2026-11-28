package tn.esprit.autoloc.web.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class EquipementDto {

    private Long idEquipement;

    @NotBlank(message = "La libellé est obligatoire")
    @Size(max = 100, message = "La libellé ne doit pas dépasser 100 caractères")
    private String libelle;
}
