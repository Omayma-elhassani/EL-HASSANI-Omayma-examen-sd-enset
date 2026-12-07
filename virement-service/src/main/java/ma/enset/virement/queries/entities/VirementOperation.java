package ma.enset.virement.queries.entities;

import jakarta.persistence.*;
import lombok.*;
import ma.enset.common.enums.StatutVirement;

import java.util.Date;

/** Historique des changements d'état d'un virement (modèle de lecture). */
@Entity
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class VirementOperation {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String virementId;
    @Temporal(TemporalType.TIMESTAMP)
    private Date date;
    @Enumerated(EnumType.STRING)
    private StatutVirement ancienStatut;
    @Enumerated(EnumType.STRING)
    private StatutVirement nouveauStatut;
    private String motif;
}
