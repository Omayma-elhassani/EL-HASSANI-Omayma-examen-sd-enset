package ma.enset.virement.queries.controllers;

import lombok.RequiredArgsConstructor;
import ma.enset.common.queries.GetAllVirementsQuery;
import ma.enset.common.queries.GetVirementByIdQuery;
import ma.enset.common.queries.GetVirementHistoryQuery;
import ma.enset.common.queries.GetVirementsByBeneficiaireQuery;
import ma.enset.virement.queries.dtos.VirementListResponse;
import ma.enset.virement.queries.dtos.VirementOperationListResponse;
import ma.enset.virement.queries.entities.Virement;
import ma.enset.virement.queries.entities.VirementOperation;
import org.axonframework.messaging.responsetypes.ResponseTypes;
import org.axonframework.queryhandling.QueryGateway;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/** Côté REQUÊTE (lecture) du CQRS pour les virements. */
@RestController
@RequestMapping("/api/virements/queries")
@RequiredArgsConstructor
public class VirementQueryController {

    private final QueryGateway queryGateway;

    @GetMapping
    public List<Virement> all(@RequestParam(name = "statut", defaultValue = "") String statut) {
        return queryGateway.query(new GetAllVirementsQuery(statut),
                ResponseTypes.instanceOf(VirementListResponse.class)).join().getItems();
    }

    @GetMapping("/{id}")
    public Virement byId(@PathVariable String id) {
        return queryGateway.query(new GetVirementByIdQuery(id), ResponseTypes.instanceOf(Virement.class)).join();
    }

    @GetMapping("/beneficiaire/{beneficiaireId}")
    public List<Virement> byBeneficiaire(@PathVariable String beneficiaireId) {
        return queryGateway.query(new GetVirementsByBeneficiaireQuery(beneficiaireId),
                ResponseTypes.instanceOf(VirementListResponse.class)).join().getItems();
    }

    @GetMapping("/{id}/historique")
    public List<VirementOperation> historique(@PathVariable String id) {
        return queryGateway.query(new GetVirementHistoryQuery(id),
                ResponseTypes.instanceOf(VirementOperationListResponse.class)).join().getItems();
    }
}
