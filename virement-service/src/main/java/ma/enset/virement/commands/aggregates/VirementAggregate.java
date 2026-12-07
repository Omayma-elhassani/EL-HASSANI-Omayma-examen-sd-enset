package ma.enset.virement.commands.aggregates;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import ma.enset.common.commands.ChangeStatutVirementCommand;
import ma.enset.common.commands.CreateVirementCommand;
import ma.enset.common.enums.StatutVirement;
import ma.enset.common.enums.TypeVirement;
import ma.enset.common.events.VirementCreatedEvent;
import ma.enset.common.events.VirementStatutChangedEvent;
import ma.enset.virement.commands.exceptions.MontantInvalideException;
import ma.enset.virement.commands.exceptions.SoldeInsuffisantException;
import ma.enset.virement.commands.exceptions.TransitionInvalideException;
import ma.enset.virement.commands.exceptions.VirementInvalideException;
import org.axonframework.commandhandling.CommandHandler;
import org.axonframework.eventsourcing.EventSourcingHandler;
import org.axonframework.modelling.command.AggregateIdentifier;
import org.axonframework.modelling.command.AggregateLifecycle;
import org.axonframework.spring.stereotype.Aggregate;

/**
 * Agrégat Event Sourcé d'un virement.
 * Règles :
 *  - montant strictement supérieur à 100 DH ;
 *  - solde du compte source suffisant (simulé par {@link #soldeCompte(String)}) ;
 *  - transitions d'état : PENDING -> EXECUTED | REJECTED | CANCELED ; les autres états sont finaux ;
 *  - un rejet doit être motivé ; à l'exécution le solde est revérifié ;
 *  - un virement INSTANTANE est exécuté immédiatement après sa création.
 */
@Aggregate
@Getter
@NoArgsConstructor
@Slf4j
public class VirementAggregate {

    public static final double MONTANT_MINIMUM = 100.0;
    public static final double SOLDE_SIMULE = 50_000.0;

    @AggregateIdentifier
    private String virementId;
    private String beneficiaireId;
    private String ribSource;
    private double montant;
    private TypeVirement type;
    private StatutVirement statut;

    // ------------------------------------------------------------------ Command handlers

    @CommandHandler
    public VirementAggregate(CreateVirementCommand command) {
        log.info("CreateVirementCommand reçue : {}", command.getId());
        if (command.getBeneficiaireId() == null || command.getBeneficiaireId().isBlank())
            throw new VirementInvalideException("Le bénéficiaire est obligatoire");
        if (command.getRibSource() == null || !command.getRibSource().matches("\\d{24}"))
            throw new VirementInvalideException("RIB du compte débité invalide (24 chiffres attendus)");
        if (command.getType() == null)
            throw new VirementInvalideException("Le type de virement (NORMAL ou INSTANTANE) est obligatoire");
        if (command.getMontant() <= MONTANT_MINIMUM)
            throw new MontantInvalideException("Le montant doit être strictement supérieur à "
                    + MONTANT_MINIMUM + " DH (reçu : " + command.getMontant() + ")");
        verifierSolde(command.getRibSource(), command.getMontant());

        AggregateLifecycle.apply(new VirementCreatedEvent(
                command.getId(), command.getBeneficiaireId(), command.getRibSource(), command.getMontant(),
                command.getDescription(), command.getType(), StatutVirement.PENDING));

        if (command.getType() == TypeVirement.INSTANTANE) {
            AggregateLifecycle.apply(new VirementStatutChangedEvent(
                    command.getId(), StatutVirement.PENDING, StatutVirement.EXECUTED,
                    "Virement instantané exécuté immédiatement"));
        }
    }

    @CommandHandler
    public void handle(ChangeStatutVirementCommand command) {
        StatutVirement cible = command.getNouveauStatut();
        log.info("ChangeStatutVirementCommand {} : {} -> {}", command.getId(), statut, cible);
        if (cible == null)
            throw new VirementInvalideException("Le nouveau statut est obligatoire");
        if (!statut.peutPasserA(cible))
            throw new TransitionInvalideException("Transition interdite : " + statut + " -> " + cible
                    + " (transitions autorisées depuis " + statut + " : " + statut.transitionsAutorisees() + ")");
        if (cible == StatutVirement.REJECTED && (command.getMotif() == null || command.getMotif().isBlank()))
            throw new VirementInvalideException("Un motif est obligatoire pour rejeter un virement");
        if (cible == StatutVirement.EXECUTED)
            verifierSolde(ribSource, montant); // le solde a pu évoluer depuis la création

        AggregateLifecycle.apply(new VirementStatutChangedEvent(command.getId(), statut, cible, command.getMotif()));
    }

    // ------------------------------------------------------------------ Event sourcing handlers

    @EventSourcingHandler
    public void on(VirementCreatedEvent event) {
        this.virementId = event.getId();
        this.beneficiaireId = event.getBeneficiaireId();
        this.ribSource = event.getRibSource();
        this.montant = event.getMontant();
        this.type = event.getType();
        this.statut = event.getStatut();
    }

    @EventSourcingHandler
    public void on(VirementStatutChangedEvent event) {
        this.statut = event.getNouveauStatut();
    }

    // ------------------------------------------------------------------ Règles métier

    private void verifierSolde(String rib, double montantDemande) {
        double solde = soldeCompte(rib);
        if (solde < montantDemande)
            throw new SoldeInsuffisantException("Solde insuffisant sur le compte " + rib
                    + " : solde = " + solde + " DH, montant demandé = " + montantDemande + " DH");
    }

    /**
     * Simule l'appel au service REST de gestion des comptes
     * (ex : GET https://comptes-service/api/comptes/{rib}/solde).
     * Pour le POC, chaque compte dispose d'un solde de 50 000 DH.
     */
    private double soldeCompte(String rib) {
        return SOLDE_SIMULE;
    }
}
