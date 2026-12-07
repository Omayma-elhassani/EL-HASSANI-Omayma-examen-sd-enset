package ma.enset.common.dtos;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import ma.enset.common.enums.TypePersonne;

import java.util.Date;

/** Réponse des requêtes bénéficiaires (partagée pour être lisible par les autres services via Axon Server). */
@Data @NoArgsConstructor @AllArgsConstructor @Builder
public class BeneficiaireDTO {
    private String id;
    private String nom;
    private String prenom;
    private String rib;
    private TypePersonne typePersonne;
    private Date dateCreation;
    private Date dateModification;
}
