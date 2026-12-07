package ma.enset.virement.queries.repositories;

import ma.enset.common.enums.StatutVirement;
import ma.enset.virement.queries.entities.Virement;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface VirementRepository extends JpaRepository<Virement, String> {
    List<Virement> findByStatutOrderByDateDesc(StatutVirement statut);
    List<Virement> findByBeneficiaireIdOrderByDateDesc(String beneficiaireId);
    List<Virement> findAllByOrderByDateDesc();
}
