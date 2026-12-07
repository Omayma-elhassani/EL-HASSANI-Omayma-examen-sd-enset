package ma.enset.common.commands;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import ma.enset.common.enums.StatutVirement;

@Getter @Setter @NoArgsConstructor
public class ChangeStatutVirementCommand extends BaseCommand<String> {
    private StatutVirement nouveauStatut;
    private String motif;

    public ChangeStatutVirementCommand(String id, StatutVirement nouveauStatut, String motif) {
        super(id);
        this.nouveauStatut = nouveauStatut;
        this.motif = motif;
    }
}
