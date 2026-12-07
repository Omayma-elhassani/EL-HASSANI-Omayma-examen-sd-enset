package ma.enset.common.queries;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data @NoArgsConstructor @AllArgsConstructor
public class GetVirementsByBeneficiaireQuery {
    private String beneficiaireId;
}
