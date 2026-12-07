package ma.enset.beneficiaire.queries.handlers;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import ma.enset.beneficiaire.queries.entities.Beneficiaire;
import ma.enset.beneficiaire.queries.repositories.BeneficiaireRepository;
import ma.enset.common.events.BeneficiaireCreatedEvent;
import ma.enset.common.events.BeneficiaireUpdatedEvent;
import org.axonframework.eventhandling.EventHandler;
import org.axonframework.eventhandling.Timestamp;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.Date;

/** Projection : met à jour le modèle de lecture à partir des événements publiés par Axon Server. */
@Component
@RequiredArgsConstructor
@Slf4j
@Transactional
public class BeneficiaireEventHandler {

    private final BeneficiaireRepository repository;

    @EventHandler
    public void on(BeneficiaireCreatedEvent event, @Timestamp Instant timestamp) {
        log.info("Projection BeneficiaireCreatedEvent {}", event.getId());
        repository.save(Beneficiaire.builder()
                .id(event.getId())
                .nom(event.getNom())
                .prenom(event.getPrenom())
                .rib(event.getRib())
                .typePersonne(event.getTypePersonne())
                .dateCreation(Date.from(timestamp))
                .build());
    }

    @EventHandler
    public void on(BeneficiaireUpdatedEvent event, @Timestamp Instant timestamp) {
        log.info("Projection BeneficiaireUpdatedEvent {}", event.getId());
        Beneficiaire b = repository.findById(event.getId()).orElseThrow();
        b.setNom(event.getNom());
        b.setPrenom(event.getPrenom());
        b.setRib(event.getRib());
        b.setTypePersonne(event.getTypePersonne());
        b.setDateModification(Date.from(timestamp));
        repository.save(b);
    }
}
