package tn.esprit.autoloc.web.mapper;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import tn.esprit.autoloc.domain.Agence;
import tn.esprit.autoloc.web.dto.AgenceDto;

import java.util.List;

@Mapper(componentModel = "spring")
public interface AgenceMapper {

    // Entité -> DTO
    AgenceDto toDto(Agence agence);

    // DTO -> Entité (les relations ne viennent pas du DTO)
    @Mapping(target = "vehicules", ignore = true)
    @Mapping(target = "employes", ignore = true)
    Agence toEntity(AgenceDto dto);

    // Listes
    List<AgenceDto> toDtoList(List<Agence> agences);

    List<Agence> toEntityList(List<AgenceDto> dtos);
}
