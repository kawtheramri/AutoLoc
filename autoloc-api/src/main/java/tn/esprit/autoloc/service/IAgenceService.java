package tn.esprit.autoloc.service;

import tn.esprit.autoloc.domain.Agence;
import tn.esprit.autoloc.repository.dto.AgenceNbEmployesDto;
import tn.esprit.autoloc.repository.dto.AgenceNbVehiculesDto;

import java.util.List;

public interface IAgenceService extends IGenericService<Agence, Long> {

    boolean hasVehicules(Long id);

    Agence findByNom(String nom);

    List<Agence> findByAdresse(String adresse);

    List<AgenceNbVehiculesDto> findNbVehiculesParAgence();

    List<AgenceNbEmployesDto> findNbEmployesParAgence();

    void controlerEffectifs();
}