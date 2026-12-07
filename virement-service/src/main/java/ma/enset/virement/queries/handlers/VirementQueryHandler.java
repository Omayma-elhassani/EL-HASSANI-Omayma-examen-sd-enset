package ma.enset.virement.queries.handlers;

import lombok.RequiredArgsConstructor;
import ma.enset.common.enums.StatutVirement;
import ma.enset.common.queries.GetAllVirementsQuery;
import ma.enset.common.queries.GetVirementByIdQuery;
import ma.enset.common.queries.GetVirementHistoryQuery;
import ma.enset.common.queries.GetVirementsByBeneficiaireQuery;
import ma.enset.virement.queries.dtos.VirementListResponse;
import ma.enset.virement.queries.dtos.VirementOperationListResponse;
import ma.enset.virement.queries.entities.Virement;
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
    public VirementListResponse on(GetAllVirementsQuery query) {
        List<Virement> list = (query.getStatut() == null || query.getStatut().isBlank())
                ? virementRepository.findAllByOrderByDateDesc()
                : virementRepository.findByStatutOrderByDateDesc(StatutVirement.valueOf(query.getStatut().toUpperCase()));
        return new VirementListResponse(list);
    }

    @QueryHandler
    public Virement on(GetVirementByIdQuery query) {
        return virementRepository.findById(query.getId())
                .orElseThrow(() -> new RuntimeException("Virement introuvable : " + query.getId()));
    }

    @QueryHandler
    public VirementListResponse on(GetVirementsByBeneficiaireQuery query) {
        return new VirementListResponse(virementRepository.findByBeneficiaireIdOrderByDateDesc(query.getBeneficiaireId()));
    }

    @QueryHandler
    public VirementOperationListResponse on(GetVirementHistoryQuery query) {
        return new VirementOperationListResponse(operationRepository.findByVirementIdOrderByIdAsc(query.getVirementId()));
    }
}
