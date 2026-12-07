package ma.enset.common.dtos;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.ArrayList;
import java.util.List;

/**
 * Enveloppe d'une liste de bénéficiaires renvoyée par les @QueryHandler.
 * Une List "nue" perd le type de ses éléments lors de la sérialisation Jackson par Axon Server ;
 * le champ générique de cette classe permet à Jackson de reconstruire des BeneficiaireDTO.
 */
@Data @NoArgsConstructor @AllArgsConstructor
public class BeneficiaireListDTO {
    private List<BeneficiaireDTO> items = new ArrayList<>();
}
