package ma.enset.virement.mcp;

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
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.stereotype.Component;

import java.util.List;

/** Outils MCP (lecture seule) exposés au chat-bot-service. */
@Component
@RequiredArgsConstructor
public class VirementMcpTools {

    private final QueryGateway queryGateway;

    @Tool(name = "listerVirements",
          description = "Liste les virements, du plus récent au plus ancien. Filtre optionnel par statut : "
                  + "PENDING, EXECUTED, REJECTED ou CANCELED. Chaque virement contient l'identifiant du bénéficiaire, "
                  + "le RIB débité, le montant en DH, la description, la date, le type (NORMAL/INSTANTANE) et le statut.")
    public List<Virement> listerVirements(
            @ToolParam(description = "Statut à filtrer (PENDING, EXECUTED, REJECTED, CANCELED) ou vide pour tous",
                    required = false) String statut) {
        return queryGateway.query(new GetAllVirementsQuery(statut == null ? "" : statut),
                ResponseTypes.instanceOf(VirementListResponse.class)).join().getItems();
    }

    @Tool(name = "consulterVirement", description = "Retourne le détail d'un virement à partir de son identifiant.")
    public Virement consulterVirement(@ToolParam(description = "Identifiant (UUID) du virement") String id) {
        return queryGateway.query(new GetVirementByIdQuery(id), ResponseTypes.instanceOf(Virement.class)).join();
    }

    @Tool(name = "virementsParBeneficiaire",
          description = "Liste les virements envoyés à un bénéficiaire donné (identifiant du bénéficiaire).")
    public List<Virement> virementsParBeneficiaire(
            @ToolParam(description = "Identifiant (UUID) du bénéficiaire") String beneficiaireId) {
        return queryGateway.query(new GetVirementsByBeneficiaireQuery(beneficiaireId),
                ResponseTypes.instanceOf(VirementListResponse.class)).join().getItems();
    }

    @Tool(name = "historiqueVirement",
          description = "Retourne l'historique des changements d'état d'un virement (date, ancien statut, nouveau statut, motif).")
    public List<VirementOperation> historiqueVirement(
            @ToolParam(description = "Identifiant (UUID) du virement") String virementId) {
        return queryGateway.query(new GetVirementHistoryQuery(virementId),
                ResponseTypes.instanceOf(VirementOperationListResponse.class)).join().getItems();
    }
}
