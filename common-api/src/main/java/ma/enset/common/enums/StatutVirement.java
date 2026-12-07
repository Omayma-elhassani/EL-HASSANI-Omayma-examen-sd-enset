package ma.enset.common.enums;

import java.util.EnumSet;
import java.util.Set;

/**
 * Machine à états d'un virement.
 * <pre>
 *   PENDING --> EXECUTED
 *   PENDING --> REJECTED
 *   PENDING --> CANCELED
 *   EXECUTED / REJECTED / CANCELED : états finaux (aucune transition)
 * </pre>
 */
public enum StatutVirement {
    PENDING, EXECUTED, REJECTED, CANCELED;

    public Set<StatutVirement> transitionsAutorisees() {
        return switch (this) {
            case PENDING -> EnumSet.of(EXECUTED, REJECTED, CANCELED);
            case EXECUTED, REJECTED, CANCELED -> EnumSet.noneOf(StatutVirement.class);
        };
    }

    public boolean peutPasserA(StatutVirement cible) {
        return transitionsAutorisees().contains(cible);
    }

    public boolean estFinal() {
        return transitionsAutorisees().isEmpty();
    }
}
