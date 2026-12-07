package ma.enset.virement.queries.repositories;

import ma.enset.virement.queries.entities.VirementOperation;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface VirementOperationRepository extends JpaRepository<VirementOperation, Long> {
    List<VirementOperation> findByVirementIdOrderByIdAsc(String virementId);
}
