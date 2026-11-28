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
import tn.esprit.autoloc.domain.Reservation;
import tn.esprit.autoloc.service.IContratService;
import tn.esprit.autoloc.service.IClientService;
import tn.esprit.autoloc.service.IVehiculeService;
import tn.esprit.autoloc.service.IReservationService;
import tn.esprit.autoloc.web.dto.ReservationDto;
import tn.esprit.autoloc.web.mapper.ReservationMapper;

import java.util.List;

@RestController
@RequestMapping("/reservations")
public class ReservationController {

    private final IReservationService reservationService;
    private final ReservationMapper reservationMapper;
    private final IVehiculeService vehiculeService;
    private final IClientService clientService;
    private final IContratService contratService;

    public ReservationController(@Qualifier("reservationServiceImpl") IReservationService reservationService,
                                 ReservationMapper reservationMapper,
                                 IVehiculeService vehiculeService,
                                 IClientService clientService,
                                 IContratService contratService) {
        this.reservationService = reservationService;
        this.reservationMapper = reservationMapper;
        this.vehiculeService = vehiculeService;
        this.clientService = clientService;
        this.contratService = contratService;
    }

    @GetMapping
    public List<ReservationDto> findAll() {
        return reservationMapper.toDtoList(reservationService.findAll());
    }

    @GetMapping("/{id}")
    public ReservationDto findById(@PathVariable Long id) {
        return reservationMapper.toDto(reservationService.findById(id));
    }

    // Ajout
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ReservationDto create(@Valid @RequestBody ReservationDto reservationDto) {
        if (reservationDto.getIdReservation() != null) {
            throw new IllegalArgumentException("L'identifiant doit être vide à la création");
        }
        Reservation reservation = reservationMapper.toEntity(reservationDto);
        if (reservationDto.getVehiculeId() != null) {
            reservation.setVehicule(vehiculeService.findById(reservationDto.getVehiculeId()));
        }
        if (reservationDto.getClientId() != null) {
            reservation.setClient(clientService.findById(reservationDto.getClientId()));
        }
        if (reservationDto.getContratId() != null) {
            reservation.setContrat(contratService.findById(reservationDto.getContratId()));
        }
        return reservationMapper.toDto(reservationService.save(reservation));
    }

    // Modification
    @PutMapping("/{id}")
    public ReservationDto update(@PathVariable Long id, @Valid @RequestBody ReservationDto reservationDto) {
        Reservation existant = reservationService.findById(id);   // lève l'exception "introuvable" → 404
        Reservation reservation = reservationMapper.toEntity(reservationDto);
        reservation.setIdReservation(id);        // l'id du chemin gagne sur celui du corps
        reservation.setVehicule(existant.getVehicule());
        reservation.setClient(existant.getClient());
        reservation.setContrat(existant.getContrat());
        return reservationMapper.toDto(reservationService.save(reservation));
    }

    // Suppression
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        reservationService.deleteById(id);
    }
}
