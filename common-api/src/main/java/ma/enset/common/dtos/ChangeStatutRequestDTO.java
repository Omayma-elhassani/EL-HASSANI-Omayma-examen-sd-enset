package ma.enset.common.dtos;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import ma.enset.common.enums.StatutVirement;

@Data @NoArgsConstructor @AllArgsConstructor
public class ChangeStatutRequestDTO {
    private StatutVirement statut;
    private String motif;
}
