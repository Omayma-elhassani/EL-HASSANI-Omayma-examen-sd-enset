package ma.enset.beneficiaire.queries.controllers;

import lombok.RequiredArgsConstructor;
import ma.enset.common.dtos.BeneficiaireDTO;
import ma.enset.common.dtos.BeneficiaireListDTO;
import ma.enset.common.queries.GetAllBeneficiairesQuery;
import ma.enset.common.queries.GetBeneficiaireByIdQuery;
import org.axonframework.messaging.responsetypes.ResponseTypes;
import org.axonframework.queryhandling.QueryGateway;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/** Côté REQUÊTE (lecture) du CQRS : passe par le QueryGateway d'Axon. */
@RestController
@RequestMapping("/api/beneficiaires/queries")
@RequiredArgsConstructor
public class BeneficiaireQueryController {

    private final QueryGateway queryGateway;

    @GetMapping
    public List<BeneficiaireDTO> all(@RequestParam(name = "motCle", defaultValue = "") String motCle) {
        return queryGateway.query(new GetAllBeneficiairesQuery(motCle),
                ResponseTypes.instanceOf(BeneficiaireListDTO.class)).join().getItems();
    }

    @GetMapping("/{id}")
    public BeneficiaireDTO byId(@PathVariable String id) {
        return queryGateway.query(new GetBeneficiaireByIdQuery(id),
                ResponseTypes.instanceOf(BeneficiaireDTO.class)).join();
    }
}
