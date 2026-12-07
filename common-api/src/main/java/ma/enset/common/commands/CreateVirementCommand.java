package ma.enset.common.commands;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import ma.enset.common.enums.TypeVirement;

@Getter @Setter @NoArgsConstructor
public class CreateVirementCommand extends BaseCommand<String> {
    private String beneficiaireId;
    private String ribSource;
    private double montant;
    private String description;
    private TypeVirement type;

    public CreateVirementCommand(String id, String beneficiaireId, String ribSource, double montant,
                                 String description, TypeVirement type) {
        super(id);
        this.beneficiaireId = beneficiaireId;
        this.ribSource = ribSource;
        this.montant = montant;
        this.description = description;
        this.type = type;
    }
}
