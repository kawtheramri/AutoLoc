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
import tn.esprit.autoloc.domain.Equipement;
import tn.esprit.autoloc.service.IEquipementService;
import tn.esprit.autoloc.web.dto.EquipementDto;
import tn.esprit.autoloc.web.mapper.EquipementMapper;

import java.util.List;

@RestController
@RequestMapping("/equipements")
public class EquipementController {

    private final IEquipementService equipementService;
    private final EquipementMapper equipementMapper;

    public EquipementController(@Qualifier("equipementServiceImpl") IEquipementService equipementService,
                                EquipementMapper equipementMapper) {
        this.equipementService = equipementService;
        this.equipementMapper = equipementMapper;
    }

    @GetMapping
    public List<EquipementDto> findAll() {
        return equipementMapper.toDtoList(equipementService.findAll());
    }

    @GetMapping("/{id}")
    public EquipementDto findById(@PathVariable Long id) {
        return equipementMapper.toDto(equipementService.findById(id));
    }

    // Ajout
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public EquipementDto create(@Valid @RequestBody EquipementDto equipementDto) {
        if (equipementDto.getIdEquipement() != null) {
            throw new IllegalArgumentException("L'identifiant doit être vide à la création");
        }
        Equipement equipement = equipementMapper.toEntity(equipementDto);
        return equipementMapper.toDto(equipementService.save(equipement));
    }

    // Modification
    @PutMapping("/{id}")
    public EquipementDto update(@PathVariable Long id, @Valid @RequestBody EquipementDto equipementDto) {
        equipementService.findById(id);          // lève l'exception "introuvable" → 404
        Equipement equipement = equipementMapper.toEntity(equipementDto);
        equipement.setIdEquipement(id);         // l'id du chemin gagne sur celui du corps
        return equipementMapper.toDto(equipementService.save(equipement));
    }

    // Suppression
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        equipementService.deleteById(id);
    }
}
