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
import tn.esprit.autoloc.domain.Employe;
import tn.esprit.autoloc.service.IAgenceService;
import tn.esprit.autoloc.service.IEmployeService;
import tn.esprit.autoloc.web.dto.EmployeDto;
import tn.esprit.autoloc.web.mapper.EmployeMapper;

import java.util.List;

@RestController
@RequestMapping("/employes")
public class EmployeController {

    private final IEmployeService employeService;
    private final EmployeMapper employeMapper;
    private final IAgenceService agenceService;

    public EmployeController(@Qualifier("employeServiceImpl") IEmployeService employeService,
                             EmployeMapper employeMapper,
                             @Qualifier("agenceServiceImpl") IAgenceService agenceService) {
        this.employeService = employeService;
        this.employeMapper = employeMapper;
        this.agenceService = agenceService;
    }

    @GetMapping
    public List<EmployeDto> findAll() {
        return employeMapper.toDtoList(employeService.findAll());
    }

    @GetMapping("/{id}")
    public EmployeDto findById(@PathVariable Long id) {
        return employeMapper.toDto(employeService.findById(id));
    }

    // Ajout
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public EmployeDto create(@Valid @RequestBody EmployeDto employeDto) {
        if (employeDto.getIdEmploye() != null) {
            throw new IllegalArgumentException("L'identifiant doit être vide à la création");
        }
        Employe employe = employeMapper.toEntity(employeDto);
        if (employeDto.getAgenceId() != null) {
            employe.setAgence(agenceService.findById(employeDto.getAgenceId()));
        }
        return employeMapper.toDto(employeService.save(employe));
    }

    // Modification
    @PutMapping("/{id}")
    public EmployeDto update(@PathVariable Long id, @Valid @RequestBody EmployeDto employeDto) {
        Employe existant = employeService.findById(id);   // lève l'exception "introuvable" → 404
        Employe employe = employeMapper.toEntity(employeDto);
        employe.setIdEmploye(id);             // l'id du chemin gagne sur celui du corps
        employe.setAgence(existant.getAgence());    // on garde les relations
        return employeMapper.toDto(employeService.save(employe));
    }

    // Suppression
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        employeService.deleteById(id);
    }
}
