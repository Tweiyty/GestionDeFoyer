
package tn.esprim.gestiondefoyer.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import tn.esprim.gestiondefoyer.entity.Chambre;

import java.util.List;

public interface ChambreRepository
        extends JpaRepository<Chambre, Long> {

    List<Chambre> findByBloc_IdBloc(Long idBloc);
}
