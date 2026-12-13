
package tn.esprim.gestiondefoyer.services;

import tn.esprim.gestiondefoyer.entity.Reservation;
import tn.esprim.gestiondefoyer.entity.Chambre;
import tn.esprim.gestiondefoyer.entity.TypeChambre;

import java.util.List;
import java.util.Optional;
import java.util.Date;

public interface IReservationService {

    Reservation save(Reservation reservation);
    List<Reservation> findAll();
    Optional<Reservation> findById(Long id);
    Reservation update(Long id, Reservation reservation);
    void deleteById(Long id);

    Reservation ajouterReservation(Long idBloc, Long cinEtudiant);

    Reservation annulerReservation(Long cinEtudiant);

    List<Reservation> getReservationParAnneeUniversitaireEtNomUniversite(
            Date anneeUniversite, String nomUniversite);

    List<Chambre> getChambresNonReserveParNomUniversiteEtTypeChambre(
            String nomUniversite, TypeChambre type);
}
