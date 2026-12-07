package ma.enset.beneficiaire.queries.entities;

import jakarta.persistence.*;
import lombok.*;
import ma.enset.common.enums.TypePersonne;

import java.util.Date;

/** Modèle de LECTURE (projection alimentée par les événements). */
@Entity
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class Beneficiaire {
    @Id
    private String id;
    private String nom;
    private String prenom;
    @Column(length = 24)
    private String rib;
    @Enumerated(EnumType.STRING)
    private TypePersonne typePersonne;
    @Temporal(TemporalType.TIMESTAMP)
    private Date dateCreation;
    @Temporal(TemporalType.TIMESTAMP)
    private Date dateModification;
}
