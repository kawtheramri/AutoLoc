package tn.esprit.autoloc.web.dto;

import lombok.Data;
import lombok.EqualsAndHashCode;
import java.util.ArrayList;
import java.util.List;

@Data
@EqualsAndHashCode(callSuper = true)
public class AgenceEmployesDto extends AgenceDto {
    private List<EmployeDto> employes = new ArrayList<>();
}
