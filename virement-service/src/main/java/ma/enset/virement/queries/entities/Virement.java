package ma.enset.virement.queries.entities;

import jakarta.persistence.*;
import lombok.*;
import ma.enset.common.enums.StatutVirement;
import ma.enset.common.enums.TypeVirement;

import java.util.Date;

/** Modèle de LECTURE d'un virement. */
@Entity
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class Virement {
    @Id
    private String id;
    private String beneficiaireId;
    @Column(length = 24)
    private String ribSource;
    private double montant;
    private String description;
    @Temporal(TemporalType.TIMESTAMP)
    private Date date;
    @Enumerated(EnumType.STRING)
    private TypeVirement type;
    @Enumerated(EnumType.STRING)
    private StatutVirement statut;
    @Temporal(TemporalType.TIMESTAMP)
    private Date dateDernierChangement;
}
