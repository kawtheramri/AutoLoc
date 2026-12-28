package tn.esprit.autoloc.web.controller;

import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import tn.esprit.autoloc.calcul.VehiculeOffre;
import tn.esprit.autoloc.domain.Agence;
import tn.esprit.autoloc.domain.Employe;
import tn.esprit.autoloc.repository.dto.AgenceNbEmployesDto;
import tn.esprit.autoloc.repository.dto.AgenceNbVehiculesDto;
import tn.esprit.autoloc.service.IAgenceEmployeService;
import tn.esprit.autoloc.service.IAgenceService;
import tn.esprit.autoloc.service.IAgenceSimulation;
import tn.esprit.autoloc.web.dto.AgenceDto;
import tn.esprit.autoloc.web.dto.AgenceEmployesDto;
import tn.esprit.autoloc.web.mapper.AgenceMapper;

import java.util.HashSet;
import java.util.List;

@RestController
@RequestMapping("/agences")
public class AgenceController {

    private final IAgenceService agenceService;
    private final IAgenceSimulation simulation;
    private final IAgenceEmployeService agenceEmployes;
    private final AgenceMapper agenceMapper;

    public AgenceController(@Qualifier("agenceServiceImpl") IAgenceService agenceService,
                            @Qualifier("agenceServiceImpl") IAgenceSimulation simulation,
                            IAgenceEmployeService agenceEmployes,
                            AgenceMapper agenceMapper) {
        this.agenceService = agenceService;
        this.simulation = simulation;
        this.agenceEmployes = agenceEmployes;
        this.agenceMapper = agenceMapper;
    }

    @GetMapping
    public List<AgenceDto> findAll() {
        return agenceMapper.toDtoList(agenceService.findAll());
    }

    @GetMapping("/{id}")
    public AgenceDto findById(@PathVariable Long id) {
        return agenceMapper.toDto(agenceService.findById(id));
    }

    // Chap 11 - Étape 4 : recherche par nom exact (404 si introuvable, 300 si non unique)
    @GetMapping("/findByNom")
    public AgenceDto findByNom(@RequestParam String nom) {
        return agenceMapper.toDto(agenceService.findByNom(nom));
    }

    // Chap 11 - Étape 6 : recherche par partie de l'adresse
    @GetMapping("/findByAdresse")
    public List<AgenceDto> findByAdresse(@RequestParam String adresse) {
        return agenceMapper.toDtoList(agenceService.findByAdresse(adresse));
    }

    // Chap 11 - Étape 15 : agences avec leur nombre de véhicules
    @GetMapping("/nbVehicules")
    public List<AgenceNbVehiculesDto> findNbVehiculesParAgence() {
        return agenceService.findNbVehiculesParAgence();
    }

    @GetMapping("/nbEmployes")
    public List<AgenceNbEmployesDto> findNbEmployesParAgence() {
        return agenceService.findNbEmployesParAgence();
    }

    @GetMapping("/{id}/simuler")
    public String simuler(@PathVariable Long id,
                          @RequestParam("jours") int jours,
                          @RequestParam("offre") VehiculeOffre offre) {
        Agence agence = agenceService.findById(id);   // 404 si l'agence n'existe pas
        return simulation.simuler(agence, jours, offre);
    }

    // Étape 21 : ajout
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public AgenceDto create(@Valid @RequestBody AgenceDto dto) {
        if (dto.getIdAgence() != null) {
            throw new IllegalArgumentException("L'identifiant doit être vide à la création");
        }
        Agence agence = agenceMapper.toEntity(dto);
        return agenceMapper.toDto(agenceService.save(agence));
    }

    // Étape 24 : modification
    @PutMapping("/{id}")
    public AgenceDto update(@PathVariable Long id, @Valid @RequestBody AgenceDto dto) {
        agenceService.findById(id);          // lève l'exception "introuvable" → 404
        Agence agence = agenceMapper.toEntity(dto);
        agence.setIdAgence(id);              // l'id du chemin gagne sur celui du corps
        return agenceMapper.toDto(agenceService.save(agence));
    }

    // Étape 12 : affecter les employés d'une agence (pas de @Valid, voir étape 16)
    @PutMapping("/{id}/employes")
    public AgenceDto ajouterEmployes(@PathVariable Long id, @RequestBody AgenceEmployesDto dto) {
        Agence agence = agenceMapper.toEntity(dto);
        agence.setEmployes(new HashSet<>(dto.getEmployes().stream()
                .map(employeDto -> Employe.builder()
                        .idEmploye(employeDto.getIdEmploye())
                        .nom(employeDto.getNom())
                        .prenom(employeDto.getPrenom())
                        .role(employeDto.getRole())
                        .build())
                .toList()));
        return agenceMapper.toDto(agenceEmployes.ajouterEmployes(id, agence));
    }

    // Étape 25 : suppression
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        agenceService.deleteById(id);
    }
}