package ma.enset.beneficiaire.queries.handlers;

import lombok.RequiredArgsConstructor;
import ma.enset.beneficiaire.queries.entities.Beneficiaire;
import ma.enset.beneficiaire.queries.repositories.BeneficiaireRepository;
import ma.enset.common.dtos.BeneficiaireDTO;
import ma.enset.common.dtos.BeneficiaireListDTO;
import ma.enset.common.queries.GetAllBeneficiairesQuery;
import ma.enset.common.queries.GetBeneficiaireByIdQuery;
import org.axonframework.queryhandling.QueryHandler;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
@RequiredArgsConstructor
public class BeneficiaireQueryHandler {

    private final BeneficiaireRepository repository;

    @QueryHandler
    public BeneficiaireListDTO on(GetAllBeneficiairesQuery query) {
        List<Beneficiaire> list = (query.getMotCle() == null || query.getMotCle().isBlank())
                ? repository.findAll()
                : repository.findByNomContainsIgnoreCaseOrPrenomContainsIgnoreCase(query.getMotCle(), query.getMotCle());
        return new BeneficiaireListDTO(list.stream().map(BeneficiaireQueryHandler::toDto).toList());
    }

    @QueryHandler
    public BeneficiaireDTO on(GetBeneficiaireByIdQuery query) {
        return repository.findById(query.getId())
                .map(BeneficiaireQueryHandler::toDto)
                .orElseThrow(() -> new RuntimeException("Bénéficiaire introuvable : " + query.getId()));
    }

    static BeneficiaireDTO toDto(Beneficiaire b) {
        return BeneficiaireDTO.builder()
                .id(b.getId()).nom(b.getNom()).prenom(b.getPrenom()).rib(b.getRib())
                .typePersonne(b.getTypePersonne())
                .dateCreation(b.getDateCreation()).dateModification(b.getDateModification())
                .build();
    }
}
