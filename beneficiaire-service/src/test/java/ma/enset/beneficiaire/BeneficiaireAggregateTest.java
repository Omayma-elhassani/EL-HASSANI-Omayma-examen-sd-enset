package ma.enset.beneficiaire;

import ma.enset.beneficiaire.commands.aggregates.BeneficiaireAggregate;
import ma.enset.beneficiaire.commands.exceptions.BeneficiaireInvalideException;
import ma.enset.beneficiaire.commands.exceptions.RibInvalideException;
import ma.enset.common.commands.CreateBeneficiaireCommand;
import ma.enset.common.commands.UpdateBeneficiaireCommand;
import ma.enset.common.enums.TypePersonne;
import ma.enset.common.events.BeneficiaireCreatedEvent;
import ma.enset.common.events.BeneficiaireUpdatedEvent;
import org.axonframework.test.aggregate.AggregateTestFixture;
import org.axonframework.test.aggregate.FixtureConfiguration;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/** Tests unitaires de l'agrégat (given / when / then) avec le fixture Axon. */
class BeneficiaireAggregateTest {

    static final String RIB_VALIDE = "011780000012345678901296";
    static final String RIB_VALIDE_2 = "230780000098765432109852";
    static final String RIB_CLE_FAUSSE = "011780000012345678901297";

    private FixtureConfiguration<BeneficiaireAggregate> fixture;

    @BeforeEach
    void setUp() {
        fixture = new AggregateTestFixture<>(BeneficiaireAggregate.class);
    }

    @Test
    @DisplayName("Création d'un bénéficiaire valide -> BeneficiaireCreatedEvent")
    void creationValide() {
        fixture.givenNoPriorActivity()
                .when(new CreateBeneficiaireCommand("B1", "Alami", "Ahmed", RIB_VALIDE, TypePersonne.PHYSIQUE))
                .expectSuccessfulHandlerExecution()
                .expectEvents(new BeneficiaireCreatedEvent("B1", "Alami", "Ahmed", RIB_VALIDE, TypePersonne.PHYSIQUE));
    }

    @Test
    @DisplayName("Personne morale sans prénom acceptée")
    void personneMoraleSansPrenom() {
        fixture.givenNoPriorActivity()
                .when(new CreateBeneficiaireCommand("B2", "ONEE", null, RIB_VALIDE, TypePersonne.MORALE))
                .expectSuccessfulHandlerExecution()
                .expectEvents(new BeneficiaireCreatedEvent("B2", "ONEE", null, RIB_VALIDE, TypePersonne.MORALE));
    }

    @Test
    @DisplayName("RIB avec une mauvaise clé -> RibInvalideException")
    void ribCleInvalide() {
        fixture.givenNoPriorActivity()
                .when(new CreateBeneficiaireCommand("B3", "Alami", "Ahmed", RIB_CLE_FAUSSE, TypePersonne.PHYSIQUE))
                .expectException(RibInvalideException.class)
                .expectNoEvents();
    }

    @Test
    @DisplayName("RIB de longueur incorrecte -> RibInvalideException")
    void ribLongueurInvalide() {
        fixture.givenNoPriorActivity()
                .when(new CreateBeneficiaireCommand("B4", "Alami", "Ahmed", "12345", TypePersonne.PHYSIQUE))
                .expectException(RibInvalideException.class);
    }

    @Test
    @DisplayName("Personne physique sans prénom -> BeneficiaireInvalideException")
    void personnePhysiqueSansPrenom() {
        fixture.givenNoPriorActivity()
                .when(new CreateBeneficiaireCommand("B5", "Alami", "", RIB_VALIDE, TypePersonne.PHYSIQUE))
                .expectException(BeneficiaireInvalideException.class);
    }

    @Test
    @DisplayName("Modification d'un bénéficiaire existant -> BeneficiaireUpdatedEvent")
    void modification() {
        fixture.given(new BeneficiaireCreatedEvent("B1", "Alami", "Ahmed", RIB_VALIDE, TypePersonne.PHYSIQUE))
                .when(new UpdateBeneficiaireCommand("B1", "Alami", "Ahmed", RIB_VALIDE_2, TypePersonne.PHYSIQUE))
                .expectSuccessfulHandlerExecution()
                .expectEvents(new BeneficiaireUpdatedEvent("B1", "Alami", "Ahmed", RIB_VALIDE_2, TypePersonne.PHYSIQUE));
    }
}
