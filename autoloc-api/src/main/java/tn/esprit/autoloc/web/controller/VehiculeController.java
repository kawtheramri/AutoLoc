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
import tn.esprit.autoloc.domain.Vehicule;
import tn.esprit.autoloc.service.IAgenceService;
import tn.esprit.autoloc.service.IVehiculeService;
import tn.esprit.autoloc.web.dto.VehiculeDto;
import tn.esprit.autoloc.web.mapper.VehiculeMapper;

import java.math.BigDecimal;
import java.util.List;

@RestController
@RequestMapping("/vehicules")
public class VehiculeController {

    private final IVehiculeService vehiculeService;
    private final VehiculeMapper vehiculeMapper;
    private final IAgenceService agenceService;

    public VehiculeController(@Qualifier("vehiculeServiceImpl") IVehiculeService vehiculeService,
                              VehiculeMapper vehiculeMapper,
                              @Qualifier("agenceServiceImpl") IAgenceService agenceService) {
        this.vehiculeService = vehiculeService;
        this.vehiculeMapper = vehiculeMapper;
        this.agenceService = agenceService;
    }

    @GetMapping
    public List<VehiculeDto> findAll() {
        return vehiculeMapper.toDtoList(vehiculeService.findAll());
    }

    @GetMapping("/{id}")
    public VehiculeDto findById(@PathVariable Long id) {
        return vehiculeMapper.toDto(vehiculeService.findById(id));
    }

    // Ajout
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public VehiculeDto create(@Valid @RequestBody VehiculeDto vehiculeDto) {
        if (vehiculeDto.getIdVehicule() != null) {
            throw new IllegalArgumentException("L'identifiant doit être vide à la création");
        }
        Vehicule vehicule = vehiculeMapper.toEntity(vehiculeDto);
        if (vehiculeDto.getAgenceId() != null) {
            vehicule.setAgence(agenceService.findById(vehiculeDto.getAgenceId()));
        }
        return vehiculeMapper.toDto(vehiculeService.save(vehicule));
    }

    // Modification
    @PutMapping("/{id}")
    public VehiculeDto update(@PathVariable Long id, @Valid @RequestBody VehiculeDto vehiculeDto) {
        Vehicule existant = vehiculeService.findById(id);   // 404 si introuvable
        Vehicule vehicule = vehiculeMapper.toEntity(vehiculeDto);
        vehicule.setIdVehicule(id);            // l'id du chemin gagne sur celui du corps
        vehicule.setAgence(existant.getAgence());           // on garde les relations
        vehicule.setReservations(existant.getReservations());
        vehicule.setEquipements(existant.getEquipements());
        return vehiculeMapper.toDto(vehiculeService.save(vehicule));
    }

    // Suppression
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        vehiculeService.deleteById(id);
    }

    // Étape 2 : désaffecter le véhicule de son agence
    @DeleteMapping("/{id}/agence")
    public VehiculeDto desaffecter(@PathVariable Long id) {
        return vehiculeMapper.toDto(vehiculeService.desaffecter(id));
    }

    // Étape 5 : affecter le véhicule à une agence
    @PutMapping("/{idVehicule}/agence/{idAgence}")
    public VehiculeDto affecterAgence(@PathVariable Long idVehicule, @PathVariable Long idAgence) {
        return vehiculeMapper.toDto(vehiculeService.affecterAgence(idVehicule, idAgence));
    }

    @PutMapping("/{idVehicule}/equipements/{idEquipement}")
    public VehiculeDto affecterEquipement(@PathVariable Long idVehicule, @PathVariable Long idEquipement) {
        return vehiculeMapper.toDto(vehiculeService.affecterEquipement(idVehicule, idEquipement));
    }

    @GetMapping("/findByTarif")
    public List<VehiculeDto> findByTarif(@RequestParam BigDecimal tarif) {
        return vehiculeMapper.toDtoList(vehiculeService.findByTarifMin(tarif));
    }
    @GetMapping("/findByImmatriculation")
    public VehiculeDto findByImmatriculation(@RequestParam String immatriculation) {
        return vehiculeMapper.toDto(vehiculeService.findByImmatriculation(immatriculation));
    }
    @GetMapping("/findByEffectifAgence")
    public List<VehiculeDto> findByEffectifAgence(@RequestParam int effectif) {
        return vehiculeMapper.toDtoList(vehiculeService.findByEffectifAgence(effectif));
    }
    @GetMapping("/marques")
    public List<String> findMarques() {
        return vehiculeService.findMarques();
    }
    @GetMapping("/tarifSuperieurMoyenne")
    public List<VehiculeDto> findTarifSuperieurMoyenne() {
        return vehiculeMapper.toDtoList(vehiculeService.findTarifSuperieurMoyenne());
    }
}