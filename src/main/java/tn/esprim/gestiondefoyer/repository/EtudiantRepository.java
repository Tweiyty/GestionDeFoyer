
package tn.esprim.gestiondefoyer.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import tn.esprim.gestiondefoyer.entity.Etudiant;

import java.util.Date;
import java.util.List;
import java.util.Optional;

public interface EtudiantRepository
        extends JpaRepository<Etudiant, Long> {

    List<Etudiant> findByDateNaissanceBetween(
            Date dateDebut,
            Date dateFin
    );

    Optional<Etudiant> findByCin(Long cin);
}
