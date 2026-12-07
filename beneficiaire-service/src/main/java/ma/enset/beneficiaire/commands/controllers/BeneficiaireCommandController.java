package ma.enset.beneficiaire.commands.controllers;

import lombok.RequiredArgsConstructor;
import ma.enset.common.commands.CreateBeneficiaireCommand;
import ma.enset.common.commands.UpdateBeneficiaireCommand;
import ma.enset.common.dtos.CreateBeneficiaireRequestDTO;
import org.axonframework.commandhandling.gateway.CommandGateway;
import org.axonframework.eventsourcing.eventstore.EventStore;
import org.springframework.web.bind.annotation.*;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

/** Côté COMMANDE (écriture) du CQRS. */
@RestController
@RequestMapping("/api/beneficiaires/commands")
@RequiredArgsConstructor
public class BeneficiaireCommandController {

    private final CommandGateway commandGateway;
    private final EventStore eventStore;

    @PostMapping
    public String create(@RequestBody CreateBeneficiaireRequestDTO request) {
        return commandGateway.sendAndWait(new CreateBeneficiaireCommand(
                UUID.randomUUID().toString(),
                request.getNom(),
                request.getPrenom(),
                request.getRib(),
                request.getTypePersonne()));
    }

    @PutMapping("/{id}")
    public Map<String, String> update(@PathVariable String id, @RequestBody CreateBeneficiaireRequestDTO request) {
        commandGateway.sendAndWait(new UpdateBeneficiaireCommand(
                id, request.getNom(), request.getPrenom(), request.getRib(), request.getTypePersonne()));
        return Map.of("id", id, "message", "Bénéficiaire modifié");
    }

    /** Consultation de l'Event Store : liste des événements d'un agrégat (preuve de l'Event Sourcing). */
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
}
