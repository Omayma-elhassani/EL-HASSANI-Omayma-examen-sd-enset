package ma.enset.virement.queries.dtos;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import ma.enset.virement.queries.entities.VirementOperation;

import java.util.ArrayList;
import java.util.List;

/** Enveloppe de liste : conserve le type des éléments lors de la sérialisation Jackson par Axon Server. */
@Data @NoArgsConstructor @AllArgsConstructor
public class VirementOperationListResponse {
    private List<VirementOperation> items = new ArrayList<>();
}
