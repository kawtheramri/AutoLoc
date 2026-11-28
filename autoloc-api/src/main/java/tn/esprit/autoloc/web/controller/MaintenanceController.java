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
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import tn.esprit.autoloc.domain.Maintenance;
import tn.esprit.autoloc.service.IMaintenanceService;
import tn.esprit.autoloc.service.IVehiculeService;
import tn.esprit.autoloc.web.dto.MaintenanceDto;
import tn.esprit.autoloc.web.mapper.MaintenanceMapper;

import java.util.List;

@RestController
@RequestMapping("/maintenances")
public class MaintenanceController {

    private final IMaintenanceService maintenanceService;
    private final MaintenanceMapper maintenanceMapper;
    private final IVehiculeService vehiculeService;

    public MaintenanceController(@Qualifier("maintenanceServiceImpl") IMaintenanceService maintenanceService,
                                 MaintenanceMapper maintenanceMapper,
                                 IVehiculeService vehiculeService) {
        this.maintenanceService = maintenanceService;
        this.maintenanceMapper = maintenanceMapper;
        this.vehiculeService = vehiculeService;
    }

    @GetMapping
    public List<MaintenanceDto> findAll() {
        return maintenanceMapper.toDtoList(maintenanceService.findAll());
    }

    @GetMapping("/{id}")
    public MaintenanceDto findById(@PathVariable Long id) {
        return maintenanceMapper.toDto(maintenanceService.findById(id));
    }

    // Ajout
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public MaintenanceDto create(@Valid @RequestBody MaintenanceDto maintenanceDto) {
        if (maintenanceDto.getIdMaintenance() != null) {
            throw new IllegalArgumentException("L'identifiant doit être vide à la création");
        }
        Maintenance maintenance = maintenanceMapper.toEntity(maintenanceDto);
        if (maintenanceDto.getVehiculeId() != null) {
            maintenance.setVehicule(vehiculeService.findById(maintenanceDto.getVehiculeId()));
        }
        return maintenanceMapper.toDto(maintenanceService.save(maintenance));
    }

    // Modification
    @PutMapping("/{id}")
    public MaintenanceDto update(@PathVariable Long id, @Valid @RequestBody MaintenanceDto maintenanceDto) {
        Maintenance existant = maintenanceService.findById(id);   // lève l'exception "introuvable" → 404
        Maintenance maintenance = maintenanceMapper.toEntity(maintenanceDto);
        maintenance.setIdMaintenance(id);      // l'id du chemin gagne sur celui du corps
        maintenance.setVehicule(existant.getVehicule());        // on garde les relations
        return maintenanceMapper.toDto(maintenanceService.save(maintenance));
    }

    // Suppression
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        maintenanceService.deleteById(id);
    }
}
