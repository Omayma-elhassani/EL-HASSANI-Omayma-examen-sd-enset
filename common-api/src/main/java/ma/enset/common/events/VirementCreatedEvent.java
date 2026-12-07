package ma.enset.common.events;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import ma.enset.common.enums.StatutVirement;
import ma.enset.common.enums.TypeVirement;

/** La date du virement correspond à l'horodatage de l'événement (métadonnée Axon, @Timestamp). */
@Getter @Setter @NoArgsConstructor
public class VirementCreatedEvent extends BaseEvent<String> {
    private String beneficiaireId;
    private String ribSource;
    private double montant;
    private String description;
    private TypeVirement type;
    private StatutVirement statut;

    public VirementCreatedEvent(String id, String beneficiaireId, String ribSource, double montant,
                                String description, TypeVirement type, StatutVirement statut) {
        super(id);
        this.beneficiaireId = beneficiaireId;
        this.ribSource = ribSource;
        this.montant = montant;
        this.description = description;
        this.type = type;
        this.statut = statut;
    }
}
