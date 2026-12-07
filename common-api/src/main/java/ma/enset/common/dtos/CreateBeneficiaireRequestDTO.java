package ma.enset.common.dtos;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import ma.enset.common.enums.TypePersonne;

@Data @NoArgsConstructor @AllArgsConstructor
public class CreateBeneficiaireRequestDTO {
    private String nom;
    private String prenom;
    private String rib;
    private TypePersonne typePersonne;
}
