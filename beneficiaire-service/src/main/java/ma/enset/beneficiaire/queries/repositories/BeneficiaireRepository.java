package ma.enset.beneficiaire.queries.repositories;

import ma.enset.beneficiaire.queries.entities.Beneficiaire;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface BeneficiaireRepository extends JpaRepository<Beneficiaire, String> {
    List<Beneficiaire> findByNomContainsIgnoreCaseOrPrenomContainsIgnoreCase(String nom, String prenom);
}
