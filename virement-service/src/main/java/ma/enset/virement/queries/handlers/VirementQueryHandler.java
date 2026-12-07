package ma.enset.virement.queries.handlers;

import lombok.RequiredArgsConstructor;
import ma.enset.common.enums.StatutVirement;
import ma.enset.common.queries.GetAllVirementsQuery;
import ma.enset.common.queries.GetVirementByIdQuery;
import ma.enset.common.queries.GetVirementHistoryQuery;
import ma.enset.common.queries.GetVirementsByBeneficiaireQuery;
import ma.enset.virement.queries.entities.Virement;
import ma.enset.virement.queries.entities.VirementOperation;
import ma.enset.virement.queries.repositories.VirementOperationRepository;
import ma.enset.virement.queries.repositories.VirementRepository;
import org.axonframework.queryhandling.QueryHandler;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
@RequiredArgsConstructor
public class VirementQueryHandler {

    private final VirementRepository virementRepository;
    private final VirementOperationRepository operationRepository;

    @QueryHandler
    public List<Virement> on(GetAllVirementsQuery query) {
        if (query.getStatut() == null || query.getStatut().isBlank())
            return virementRepository.findAllByOrderByDateDesc();
        return virementRepository.findByStatutOrderByDateDesc(StatutVirement.valueOf(query.getStatut().toUpperCase()));
    }

    @QueryHandler
    public Virement on(GetVirementByIdQuery query) {
        return virementRepository.findById(query.getId())
                .orElseThrow(() -> new RuntimeException("Virement introuvable : " + query.getId()));
    }

    @QueryHandler
    public List<Virement> on(GetVirementsByBeneficiaireQuery query) {
        return virementRepository.findByBeneficiaireIdOrderByDateDesc(query.getBeneficiaireId());
    }

    @QueryHandler
    public List<VirementOperation> on(GetVirementHistoryQuery query) {
        return operationRepository.findByVirementIdOrderByIdAsc(query.getVirementId());
    }
}
