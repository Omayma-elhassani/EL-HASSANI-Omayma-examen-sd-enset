package ma.enset.virement;

import ma.enset.common.commands.ChangeStatutVirementCommand;
import ma.enset.common.commands.CreateVirementCommand;
import ma.enset.common.enums.StatutVirement;
import ma.enset.common.enums.TypeVirement;
import ma.enset.common.events.VirementCreatedEvent;
import ma.enset.common.events.VirementStatutChangedEvent;
import ma.enset.virement.commands.aggregates.VirementAggregate;
import ma.enset.virement.commands.exceptions.MontantInvalideException;
import ma.enset.virement.commands.exceptions.SoldeInsuffisantException;
import ma.enset.virement.commands.exceptions.TransitionInvalideException;
import ma.enset.virement.commands.exceptions.VirementInvalideException;
import org.axonframework.test.aggregate.AggregateTestFixture;
import org.axonframework.test.aggregate.FixtureConfiguration;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static ma.enset.common.enums.StatutVirement.*;

/** Tests given / when / then de l'agrégat Virement (règles de création et transitions d'état). */
class VirementAggregateTest {

    static final String ID = "V1";
    static final String BEN = "B1";
    static final String RIB = "011780000012345678901296";

    private FixtureConfiguration<VirementAggregate> fixture;

    @BeforeEach
    void setUp() {
        fixture = new AggregateTestFixture<>(VirementAggregate.class);
    }

    private VirementCreatedEvent cree(double montant) {
        return new VirementCreatedEvent(ID, BEN, RIB, montant, "Loyer", TypeVirement.NORMAL, PENDING);
    }

    // ---------------------------------------------------------------- Création

    @Test
    @DisplayName("Création d'un virement NORMAL valide -> PENDING")
    void creationNormale() {
        fixture.givenNoPriorActivity()
                .when(new CreateVirementCommand(ID, BEN, RIB, 1500, "Loyer", TypeVirement.NORMAL))
                .expectSuccessfulHandlerExecution()
                .expectEvents(new VirementCreatedEvent(ID, BEN, RIB, 1500, "Loyer", TypeVirement.NORMAL, PENDING));
    }

    @Test
    @DisplayName("Virement INSTANTANE -> créé puis exécuté immédiatement")
    void creationInstantanee() {
        fixture.givenNoPriorActivity()
                .when(new CreateVirementCommand(ID, BEN, RIB, 300, "Cadeau", TypeVirement.INSTANTANE))
                .expectSuccessfulHandlerExecution()
                .expectEvents(
                        new VirementCreatedEvent(ID, BEN, RIB, 300, "Cadeau", TypeVirement.INSTANTANE, PENDING),
                        new VirementStatutChangedEvent(ID, PENDING, EXECUTED, "Virement instantané exécuté immédiatement"));
    }

    @Test
    @DisplayName("Montant égal à 100 DH -> refusé (doit être strictement supérieur)")
    void montantEgalA100() {
        fixture.givenNoPriorActivity()
                .when(new CreateVirementCommand(ID, BEN, RIB, 100, "Test", TypeVirement.NORMAL))
                .expectException(MontantInvalideException.class)
                .expectNoEvents();
    }

    @Test
    @DisplayName("Montant inférieur à 100 DH -> refusé")
    void montantInferieurA100() {
        fixture.givenNoPriorActivity()
                .when(new CreateVirementCommand(ID, BEN, RIB, 50, "Test", TypeVirement.NORMAL))
                .expectException(MontantInvalideException.class);
    }

    @Test
    @DisplayName("Montant supérieur au solde (50 000 DH simulé) -> SoldeInsuffisantException")
    void soldeInsuffisant() {
        fixture.givenNoPriorActivity()
                .when(new CreateVirementCommand(ID, BEN, RIB, 60_000, "Voiture", TypeVirement.NORMAL))
                .expectException(SoldeInsuffisantException.class)
                .expectNoEvents();
    }

    @Test
    @DisplayName("RIB source invalide -> VirementInvalideException")
    void ribSourceInvalide() {
        fixture.givenNoPriorActivity()
                .when(new CreateVirementCommand(ID, BEN, "123", 500, "Test", TypeVirement.NORMAL))
                .expectException(VirementInvalideException.class);
    }

    // ---------------------------------------------------------------- Transitions autorisées

    @Test
    @DisplayName("PENDING -> EXECUTED autorisé")
    void pendingVersExecuted() {
        fixture.given(cree(1000))
                .when(new ChangeStatutVirementCommand(ID, EXECUTED, "Exécution"))
                .expectSuccessfulHandlerExecution()
                .expectEvents(new VirementStatutChangedEvent(ID, PENDING, EXECUTED, "Exécution"));
    }

    @Test
    @DisplayName("PENDING -> REJECTED autorisé avec motif")
    void pendingVersRejected() {
        fixture.given(cree(1000))
                .when(new ChangeStatutVirementCommand(ID, REJECTED, "Suspicion de fraude"))
                .expectEvents(new VirementStatutChangedEvent(ID, PENDING, REJECTED, "Suspicion de fraude"));
    }

    @Test
    @DisplayName("PENDING -> CANCELED autorisé")
    void pendingVersCanceled() {
        fixture.given(cree(1000))
                .when(new ChangeStatutVirementCommand(ID, CANCELED, "Annulé par le client"))
                .expectEvents(new VirementStatutChangedEvent(ID, PENDING, CANCELED, "Annulé par le client"));
    }

    @Test
    @DisplayName("Rejet sans motif -> refusé")
    void rejetSansMotif() {
        fixture.given(cree(1000))
                .when(new ChangeStatutVirementCommand(ID, REJECTED, ""))
                .expectException(VirementInvalideException.class)
                .expectNoEvents();
    }

    // ---------------------------------------------------------------- Transitions interdites

    @Test
    @DisplayName("EXECUTED -> CANCELED interdit (état final)")
    void executedVersCanceled() {
        fixture.given(cree(1000), new VirementStatutChangedEvent(ID, PENDING, EXECUTED, "Exécution"))
                .when(new ChangeStatutVirementCommand(ID, CANCELED, "Trop tard"))
                .expectException(TransitionInvalideException.class)
                .expectNoEvents();
    }

    @Test
    @DisplayName("CANCELED -> EXECUTED interdit (état final)")
    void canceledVersExecuted() {
        fixture.given(cree(1000), new VirementStatutChangedEvent(ID, PENDING, CANCELED, "Annulé"))
                .when(new ChangeStatutVirementCommand(ID, EXECUTED, "Exécution"))
                .expectException(TransitionInvalideException.class);
    }

    @Test
    @DisplayName("REJECTED -> PENDING interdit")
    void rejectedVersPending() {
        fixture.given(cree(1000), new VirementStatutChangedEvent(ID, PENDING, REJECTED, "Fraude"))
                .when(new ChangeStatutVirementCommand(ID, PENDING, "Retour"))
                .expectException(TransitionInvalideException.class);
    }

    @Test
    @DisplayName("PENDING -> PENDING interdit")
    void pendingVersPending() {
        fixture.given(cree(1000))
                .when(new ChangeStatutVirementCommand(ID, PENDING, null))
                .expectException(TransitionInvalideException.class);
    }
}
