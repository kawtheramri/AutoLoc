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
import tn.esprit.autoloc.domain.Client;
import tn.esprit.autoloc.service.IClientService;
import tn.esprit.autoloc.web.dto.ClientDto;
import tn.esprit.autoloc.web.mapper.ClientMapper;

import java.util.List;

@RestController
@RequestMapping("/clients")
public class ClientController {

    private final IClientService clientService;
    private final ClientMapper clientMapper;

    public ClientController(@Qualifier("clientServiceImpl") IClientService clientService,
                            ClientMapper clientMapper) {
        this.clientService = clientService;
        this.clientMapper = clientMapper;
    }

    @GetMapping
    public List<ClientDto> findAll() {
        return clientMapper.toDtoList(clientService.findAll());
    }

    @GetMapping("/{id}")
    public ClientDto findById(@PathVariable Long id) {
        return clientMapper.toDto(clientService.findById(id));
    }

    // Ajout
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ClientDto create(@Valid @RequestBody ClientDto clientDto) {
        if (clientDto.getIdClient() != null) {
            throw new IllegalArgumentException("L'identifiant doit être vide à la création");
        }
        Client client = clientMapper.toEntity(clientDto);
        return clientMapper.toDto(clientService.save(client));
    }

    // Modification
    @PutMapping("/{id}")
    public ClientDto update(@PathVariable Long id, @Valid @RequestBody ClientDto clientDto) {
        clientService.findById(id);          // lève l'exception "introuvable" → 404
        Client client = clientMapper.toEntity(clientDto);
        client.setIdClient(id);              // l'id du chemin gagne sur celui du corps
        return clientMapper.toDto(clientService.save(client));
    }

    // Suppression
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        clientService.deleteById(id);
    }
}
