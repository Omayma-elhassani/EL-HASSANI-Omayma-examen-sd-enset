package ma.enset.virement.commands.controllers;

import lombok.RequiredArgsConstructor;
import ma.enset.common.commands.ChangeStatutVirementCommand;
import ma.enset.common.commands.CreateVirementCommand;
import ma.enset.common.dtos.BeneficiaireDTO;
import ma.enset.common.dtos.ChangeStatutRequestDTO;
import ma.enset.common.dtos.CreateVirementRequestDTO;
import ma.enset.common.enums.StatutVirement;
import ma.enset.common.queries.GetBeneficiaireByIdQuery;
import org.axonframework.commandhandling.gateway.CommandGateway;
import org.axonframework.eventsourcing.eventstore.EventStore;
import org.axonframework.messaging.responsetypes.ResponseTypes;
import org.axonframework.queryhandling.QueryGateway;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.*;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

/** Côté COMMANDE (écriture) du CQRS pour les virements. */
@RestController
@RequestMapping("/api/virements/commands")
@RequiredArgsConstructor
public class VirementCommandController {

    private final CommandGateway commandGateway;
    private final QueryGateway queryGateway;
    private final EventStore eventStore;

    @Value("${virement.verifier-beneficiaire:true}")
    private boolean verifierBeneficiaire;

    @PostMapping
    public String create(@RequestBody CreateVirementRequestDTO request) {
        if (verifierBeneficiaire) verifierBeneficiaireExiste(request.getBeneficiaireId());
        return commandGateway.sendAndWait(new CreateVirementCommand(
                UUID.randomUUID().toString(),
                request.getBeneficiaireId(),
                request.getRibSource(),
                request.getMontant(),
                request.getDescription(),
                request.getType()));
    }

    /** Changement d'état générique : {"statut":"EXECUTED|REJECTED|CANCELED","motif":"..."} */
    @PutMapping("/{id}/statut")
    public Map<String, String> changerStatut(@PathVariable String id, @RequestBody ChangeStatutRequestDTO request) {
        commandGateway.sendAndWait(new ChangeStatutVirementCommand(id, request.getStatut(), request.getMotif()));
        return Map.of("id", id, "statut", String.valueOf(request.getStatut()));
    }

    @PutMapping("/{id}/executer")
    public Map<String, String> executer(@PathVariable String id) {
        return changerStatut(id, new ChangeStatutRequestDTO(StatutVirement.EXECUTED, "Exécution"));
    }

    @PutMapping("/{id}/rejeter")
    public Map<String, String> rejeter(@PathVariable String id,
                                       @RequestParam(name = "motif", required = false) String motif) {
        return changerStatut(id, new ChangeStatutRequestDTO(StatutVirement.REJECTED, motif));
    }

    @PutMapping("/{id}/annuler")
    public Map<String, String> annuler(@PathVariable String id) {
        return changerStatut(id, new ChangeStatutRequestDTO(StatutVirement.CANCELED, "Annulé par le client"));
    }

    @GetMapping("/eventStore/{id}")
    public List<Map<String, Object>> eventStore(@PathVariable String id) {
        return eventStore.readEvents(id).asStream().map(e -> {
            Map<String, Object> m = new LinkedHashMap<>();
            m.put("sequence", e.getSequenceNumber());
            m.put("type", e.getPayloadType().getSimpleName());
            m.put("timestamp", e.getTimestamp().toString());
            m.put("payload", e.getPayload());
            return m;
        }).collect(Collectors.toList());
    }

    /** Requête inter-services via Axon Server : le bénéficiaire doit exister dans beneficiaire-service. */
    private void verifierBeneficiaireExiste(String beneficiaireId) {
        try {
            BeneficiaireDTO b = queryGateway.query(new GetBeneficiaireByIdQuery(beneficiaireId),
                    ResponseTypes.instanceOf(BeneficiaireDTO.class)).join();
            if (b == null) throw new IllegalStateException();
        } catch (Exception e) {
            throw new IllegalArgumentException("Bénéficiaire introuvable : " + beneficiaireId);
        }
    }
}
