
package tn.esprim.gestiondefoyer.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import tn.esprim.gestiondefoyer.entity.Reservation;

import java.util.List;
import java.util.Optional;

public interface ReservationRepository
        extends JpaRepository<Reservation, Long> {

    Optional<Reservation> findByEtudiants_CinAndEstValideTrue(Long cin);

    List<Reservation> findByChambre_IdChambreAndEstValideTrue(Long idChambre);
}
