package tn.esprit.autoloc.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import tn.esprit.autoloc.domain.Agence;
import tn.esprit.autoloc.repository.dto.AgenceNbEmployesDto;
import tn.esprit.autoloc.repository.dto.AgenceNbVehiculesDto;

import java.util.List;

@Repository
public interface IAgenceRepository extends JpaRepository<Agence, Long> {

    List<Agence> findByNom(String nom);

    List<Agence> findByAdresseContainingIgnoreCase(String adresse);

    @Query("SELECT new tn.esprit.autoloc.repository.dto.AgenceNbVehiculesDto(a.idAgence, a.nom, COUNT(v)) " +
            "FROM Agence a LEFT JOIN a.vehicules v " +
            "GROUP BY a.idAgence, a.nom " +
            "ORDER BY COUNT(v) DESC")
    List<AgenceNbVehiculesDto> compterVehiculesParAgence();

    @Query("SELECT new tn.esprit.autoloc.repository.dto.AgenceNbEmployesDto(a.idAgence, a.nom, a.effectif, COUNT(e)) " +
            "FROM Agence a LEFT JOIN a.employes e " +
            "GROUP BY a.idAgence, a.nom, a.effectif " +
            "ORDER BY a.idAgence")
    List<AgenceNbEmployesDto> agencesAvecStats();
}