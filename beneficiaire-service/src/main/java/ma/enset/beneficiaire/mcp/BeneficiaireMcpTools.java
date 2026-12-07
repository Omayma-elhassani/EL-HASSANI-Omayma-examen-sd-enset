package ma.enset.beneficiaire.mcp;

import lombok.RequiredArgsConstructor;
import ma.enset.common.dtos.BeneficiaireDTO;
import ma.enset.common.dtos.BeneficiaireListDTO;
import ma.enset.common.queries.GetAllBeneficiairesQuery;
import ma.enset.common.queries.GetBeneficiaireByIdQuery;
import org.axonframework.messaging.responsetypes.ResponseTypes;
import org.axonframework.queryhandling.QueryGateway;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.stereotype.Component;

import java.util.List;

/** Outils MCP (lecture seule) exposés au chat-bot-service. */
@Component
@RequiredArgsConstructor
public class BeneficiaireMcpTools {

    private final QueryGateway queryGateway;

    @Tool(name = "listerBeneficiaires",
          description = "Liste les bénéficiaires du client. Le mot clé (optionnel) filtre sur le nom ou le prénom.")
    public List<BeneficiaireDTO> listerBeneficiaires(
            @ToolParam(description = "Mot clé de recherche sur le nom ou le prénom, vide pour tout lister",
                    required = false) String motCle) {
        return queryGateway.query(new GetAllBeneficiairesQuery(motCle == null ? "" : motCle),
                ResponseTypes.instanceOf(BeneficiaireListDTO.class)).join().getItems();
    }

    @Tool(name = "consulterBeneficiaire",
          description = "Retourne le détail d'un bénéficiaire (nom, prénom, RIB, type de personne) à partir de son identifiant.")
    public BeneficiaireDTO consulterBeneficiaire(
            @ToolParam(description = "Identifiant (UUID) du bénéficiaire") String id) {
        return queryGateway.query(new GetBeneficiaireByIdQuery(id),
                ResponseTypes.instanceOf(BeneficiaireDTO.class)).join();
    }
}
