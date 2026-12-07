package ma.enset.beneficiaire.commands.aggregates;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import ma.enset.beneficiaire.commands.exceptions.BeneficiaireInvalideException;
import ma.enset.beneficiaire.commands.exceptions.RibInvalideException;
import ma.enset.common.commands.CreateBeneficiaireCommand;
import ma.enset.common.commands.UpdateBeneficiaireCommand;
import ma.enset.common.enums.TypePersonne;
import ma.enset.common.events.BeneficiaireCreatedEvent;
import ma.enset.common.events.BeneficiaireUpdatedEvent;
import org.axonframework.commandhandling.CommandHandler;
import org.axonframework.eventsourcing.EventSourcingHandler;
import org.axonframework.modelling.command.AggregateIdentifier;
import org.axonframework.modelling.command.AggregateLifecycle;
import org.axonframework.spring.stereotype.Aggregate;

import java.math.BigInteger;

/**
 * Agrégat Event Sourcé : son état n'est jamais stocké directement,
 * il est reconstruit en rejouant les événements (@EventSourcingHandler) depuis l'Event Store (Axon Server).
 */
@Aggregate
@Getter
@NoArgsConstructor // requis par Axon pour reconstruire l'agrégat
@Slf4j
public class BeneficiaireAggregate {

    @AggregateIdentifier
    private String beneficiaireId;
    private String nom;
    private String prenom;
    private String rib;
    private TypePersonne typePersonne;

    // ------------------------------------------------------------------ Décisions (Command handlers)

    @CommandHandler
    public BeneficiaireAggregate(CreateBeneficiaireCommand command) {
        log.info("CreateBeneficiaireCommand reçue : {}", command.getId());
        verifierRegles(command.getNom(), command.getPrenom(), command.getRib(), command.getTypePersonne());
        AggregateLifecycle.apply(new BeneficiaireCreatedEvent(
                command.getId(),
                command.getNom().trim(),
                command.getPrenom() == null ? null : command.getPrenom().trim(),
                command.getRib(),
                command.getTypePersonne()));
    }

    @CommandHandler
    public void handle(UpdateBeneficiaireCommand command) {
        log.info("UpdateBeneficiaireCommand reçue : {}", command.getId());
        verifierRegles(command.getNom(), command.getPrenom(), command.getRib(), command.getTypePersonne());
        AggregateLifecycle.apply(new BeneficiaireUpdatedEvent(
                command.getId(),
                command.getNom().trim(),
                command.getPrenom() == null ? null : command.getPrenom().trim(),
                command.getRib(),
                command.getTypePersonne()));
    }

    // ------------------------------------------------------------------ Évolution de l'état (Event sourcing handlers)

    @EventSourcingHandler
    public void on(BeneficiaireCreatedEvent event) {
        this.beneficiaireId = event.getId();
        this.nom = event.getNom();
        this.prenom = event.getPrenom();
        this.rib = event.getRib();
        this.typePersonne = event.getTypePersonne();
    }

    @EventSourcingHandler
    public void on(BeneficiaireUpdatedEvent event) {
        this.nom = event.getNom();
        this.prenom = event.getPrenom();
        this.rib = event.getRib();
        this.typePersonne = event.getTypePersonne();
    }

    // ------------------------------------------------------------------ Règles métier

    private void verifierRegles(String nom, String prenom, String rib, TypePersonne typePersonne) {
        if (nom == null || nom.isBlank())
            throw new BeneficiaireInvalideException("Le nom du bénéficiaire est obligatoire");
        if (typePersonne == null)
            throw new BeneficiaireInvalideException("Le type de personne (PHYSIQUE ou MORALE) est obligatoire");
        if (typePersonne == TypePersonne.PHYSIQUE && (prenom == null || prenom.isBlank()))
            throw new BeneficiaireInvalideException("Le prénom est obligatoire pour une personne physique");
        if (!ribValide(rib))
            throw new RibInvalideException("RIB invalide : " + rib
                    + " (24 chiffres attendus avec une clé RIB correcte)");
    }

    /**
     * Simule l'appel au service REST externe de validation des RIB
     * (ex : GET https://rib-validator/api/ribs/{rib}/validate).
     * Règle du RIB marocain : 24 chiffres = code banque (3) + code ville (3) + numéro de compte (16) + clé (2),
     * et le nombre formé par les 24 chiffres doit être divisible par 97.
     */
    private boolean ribValide(String rib) {
        if (rib == null || !rib.matches("\\d{24}")) return false;
        return new BigInteger(rib).mod(BigInteger.valueOf(97)).intValue() == 0;
    }
}
