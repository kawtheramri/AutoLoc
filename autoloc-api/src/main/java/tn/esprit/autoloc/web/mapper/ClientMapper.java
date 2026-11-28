package tn.esprit.autoloc.web.mapper;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import tn.esprit.autoloc.domain.Client;
import tn.esprit.autoloc.web.dto.ClientDto;

import java.util.List;

@Mapper(componentModel = "spring")
public interface ClientMapper {

    ClientDto toDto(Client client);

    @Mapping(target = "reservations", ignore = true)
    Client toEntity(ClientDto dto);

    List<ClientDto> toDtoList(List<Client> clients);

    List<Client> toEntityList(List<ClientDto> dtos);
}
