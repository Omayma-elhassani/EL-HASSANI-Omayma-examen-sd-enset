package ma.enset.virement;

import ma.enset.common.enums.StatutVirement;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.junit.jupiter.api.Assertions.assertEquals;

/** Matrice complète des transitions d'état d'un virement (4 x 4 = 16 cas). */
class StatutVirementTest {

    @ParameterizedTest(name = "{0} -> {1} : autorisée = {2}")
    @DisplayName("Matrice des transitions")
    @CsvSource({
            "PENDING,  PENDING,  false",
            "PENDING,  EXECUTED, true",
            "PENDING,  REJECTED, true",
            "PENDING,  CANCELED, true",
            "EXECUTED, PENDING,  false",
            "EXECUTED, EXECUTED, false",
            "EXECUTED, REJECTED, false",
            "EXECUTED, CANCELED, false",
            "REJECTED, PENDING,  false",
            "REJECTED, EXECUTED, false",
            "REJECTED, REJECTED, false",
            "REJECTED, CANCELED, false",
            "CANCELED, PENDING,  false",
            "CANCELED, EXECUTED, false",
            "CANCELED, REJECTED, false",
            "CANCELED, CANCELED, false"
    })
    void transitions(StatutVirement source, StatutVirement cible, boolean attendu) {
        assertEquals(attendu, source.peutPasserA(cible));
    }
}
