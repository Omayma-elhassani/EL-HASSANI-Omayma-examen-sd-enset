package ma.enset.common.dtos;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import ma.enset.common.enums.TypeVirement;

@Data @NoArgsConstructor @AllArgsConstructor
public class CreateVirementRequestDTO {
    private String beneficiaireId;
    private String ribSource;
    private double montant;
    private String description;
    private TypeVirement type;
}
