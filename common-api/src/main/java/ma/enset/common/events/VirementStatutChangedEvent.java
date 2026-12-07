package ma.enset.common.events;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import ma.enset.common.enums.StatutVirement;

import java.util.Date;

@Getter @Setter @NoArgsConstructor
public class VirementStatutChangedEvent extends BaseEvent<String> {
    private StatutVirement ancienStatut;
    private StatutVirement nouveauStatut;
    private String motif;
    private Date date;

    public VirementStatutChangedEvent(String id, StatutVirement ancienStatut, StatutVirement nouveauStatut,
                                      String motif, Date date) {
        super(id);
        this.ancienStatut = ancienStatut;
        this.nouveauStatut = nouveauStatut;
        this.motif = motif;
        this.date = date;
    }
}
