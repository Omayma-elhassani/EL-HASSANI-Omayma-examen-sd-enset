package ma.enset.common.commands;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import ma.enset.common.enums.TypePersonne;

@Getter @Setter @NoArgsConstructor
public class CreateBeneficiaireCommand extends BaseCommand<String> {
    private String nom;
    private String prenom;
    private String rib;
    private TypePersonne typePersonne;

    public CreateBeneficiaireCommand(String id, String nom, String prenom, String rib, TypePersonne typePersonne) {
        super(id);
        this.nom = nom;
        this.prenom = prenom;
        this.rib = rib;
        this.typePersonne = typePersonne;
    }
}
