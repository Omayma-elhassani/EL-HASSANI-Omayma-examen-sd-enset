package ma.enset.virement.queries.handlers;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import ma.enset.common.events.VirementCreatedEvent;
import ma.enset.common.events.VirementStatutChangedEvent;
import ma.enset.virement.queries.entities.Virement;
import ma.enset.virement.queries.entities.VirementOperation;
import ma.enset.virement.queries.repositories.VirementOperationRepository;
import ma.enset.virement.queries.repositories.VirementRepository;
import org.axonframework.eventhandling.EventHandler;
import org.axonframework.eventhandling.Timestamp;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.Date;

/** Projection des événements de virement vers le modèle de lecture (H2). */
@Component
@RequiredArgsConstructor
@Slf4j
@Transactional
public class VirementEventHandler {

    private final VirementRepository virementRepository;
    private final VirementOperationRepository operationRepository;

    @EventHandler
    public void on(VirementCreatedEvent event, @Timestamp Instant timestamp) {
        log.info("Projection VirementCreatedEvent {}", event.getId());
        Date date = Date.from(timestamp);
        virementRepository.save(Virement.builder()
                .id(event.getId())
                .beneficiaireId(event.getBeneficiaireId())
                .ribSource(event.getRibSource())
                .montant(event.getMontant())
                .description(event.getDescription())
                .type(event.getType())
                .statut(event.getStatut())
                .date(date)
                .dateDernierChangement(date)
                .build());
        operationRepository.save(VirementOperation.builder()
                .virementId(event.getId()).date(date)
                .ancienStatut(null).nouveauStatut(event.getStatut())
                .motif("Création du virement")
                .build());
    }

    @EventHandler
    public void on(VirementStatutChangedEvent event, @Timestamp Instant timestamp) {
        log.info("Projection VirementStatutChangedEvent {} : {} -> {}", event.getId(),
                event.getAncienStatut(), event.getNouveauStatut());
        Date date = Date.from(timestamp);
        Virement v = virementRepository.findById(event.getId()).orElseThrow();
        v.setStatut(event.getNouveauStatut());
        v.setDateDernierChangement(date);
        virementRepository.save(v);
        operationRepository.save(VirementOperation.builder()
                .virementId(event.getId()).date(date)
                .ancienStatut(event.getAncienStatut()).nouveauStatut(event.getNouveauStatut())
                .motif(event.getMotif())
                .build());
    }
}
