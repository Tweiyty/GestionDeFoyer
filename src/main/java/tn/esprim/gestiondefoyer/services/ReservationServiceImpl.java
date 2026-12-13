
package tn.esprim.gestiondefoyer.services;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import tn.esprim.gestiondefoyer.entity.Bloc;
import tn.esprim.gestiondefoyer.entity.Chambre;
import tn.esprim.gestiondefoyer.entity.Etudiant;
import tn.esprim.gestiondefoyer.entity.Reservation;
import tn.esprim.gestiondefoyer.entity.TypeChambre;

import tn.esprim.gestiondefoyer.repository.BlocRepository;
import tn.esprim.gestiondefoyer.repository.ChambreRepository;
import tn.esprim.gestiondefoyer.repository.EtudiantRepository;
import tn.esprim.gestiondefoyer.repository.ReservationRepository;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Optional;
import java.text.SimpleDateFormat;
import java.util.Calendar;

@Service
public class ReservationServiceImpl implements IReservationService {

    @Autowired
    private ReservationRepository reservationRepository;

    @Autowired
    private BlocRepository blocRepository;

    @Autowired
    private EtudiantRepository etudiantRepository;

    @Autowired
    private ChambreRepository chambreRepository;


    @Override
    public Reservation save(Reservation reservation) {
        return reservationRepository.save(reservation);
    }


    @Override
    public List<Reservation> findAll() {
        return reservationRepository.findAll();
    }


    @Override
    public Optional<Reservation> findById(Long id) {
        return reservationRepository.findById(id);
    }


    @Override
    public Reservation update(Long id, Reservation reservation) {
        return reservationRepository.findById(id).map(existing -> {
            existing.setAnneeUniversitaire(
                    reservation.getAnneeUniversitaire()
            );
            existing.setEstValide(reservation.isEstValide());

            return reservationRepository.save(existing);

        }).orElseThrow(() ->
                new RuntimeException("Reservation introuvable : " + id)
        );
    }


    @Override
    public void deleteById(Long id) {
        reservationRepository.deleteById(id);
    }


    @Override
    @Transactional
    public Reservation ajouterReservation(Long idBloc, Long cinEtudiant) {

        // 1. Recuperer le bloc
        Bloc bloc = blocRepository.findById(idBloc)
                .orElseThrow(() ->
                        new RuntimeException("Bloc introuvable")
                );

        // 2. Recuperer l'etudiant
        Etudiant etudiant = etudiantRepository.findByCin(cinEtudiant)
                .orElseThrow(() ->
                        new RuntimeException("Etudiant introuvable")
                );

        // 3. Verifier si l'etudiant possede deja une reservation valide
        if (reservationRepository
                .findByEtudiants_CinAndEstValideTrue(cinEtudiant)
                .isPresent()) {

            throw new RuntimeException(
                    "Cet etudiant possede deja une reservation valide"
            );
        }

        // 4. Recuperer les chambres du bloc
        List<Chambre> chambres =
                chambreRepository.findByBloc_IdBloc(idBloc);

        if (chambres.isEmpty()) {
            throw new RuntimeException(
                    "Aucune chambre dans ce bloc"
            );
        }

        // 5. Chercher une chambre disponible
        Chambre chambreDisponible = null;

        for (Chambre chambre : chambres) {

            int capacite = 0;

            if (chambre.getTypeC() == TypeChambre.SIMPLE) {
                capacite = 1;
            } else if (chambre.getTypeC() == TypeChambre.DOUBLE) {
                capacite = 2;
            } else if (chambre.getTypeC() == TypeChambre.TRIPLE) {
                capacite = 3;
            }

            // Recuperer les reservations valides de la chambre
            List<Reservation> reservations =
                    reservationRepository
                            .findByChambre_IdChambreAndEstValideTrue(
                                    chambre.getIdChambre()
                            );

            // Compter les etudiants deja dans la chambre
            int nombreEtudiants = reservations.stream()
                    .mapToInt(r ->
                            r.getEtudiants() == null
                                    ? 0
                                    : r.getEtudiants().size()
                    )
                    .sum();

            if (capacite > 0 && nombreEtudiants < capacite) {
                chambreDisponible = chambre;
                break;
            }
        }

        // 6. Verifier la disponibilite
        if (chambreDisponible == null) {
            throw new RuntimeException(
                    "Aucune chambre disponible dans ce bloc"
            );
        }

        // 7. Creer la reservation
        Date anneeUniversitaire = new Date();

        String annee = new SimpleDateFormat("yyyy")
                .format(anneeUniversitaire);

        Reservation reservation = new Reservation();

        reservation.setNumReservation(
                chambreDisponible.getNumeroChambre()
                        + "-" + bloc.getNomBloc()
                        + "-" + annee
        );

        reservation.setAnneeUniversitaire(anneeUniversitaire);
        reservation.setEstValide(true);
        reservation.setChambre(chambreDisponible);

        reservation.setEtudiants(new ArrayList<>());
        reservation.getEtudiants().add(etudiant);

        // 8. Sauvegarder la reservation
        Reservation savedReservation =
                reservationRepository.save(reservation);

        // 9. Mettre a jour le cote proprietaire ManyToMany
        if (etudiant.getReservations() == null) {
            etudiant.setReservations(new ArrayList<>());
        }

        etudiant.getReservations().add(savedReservation);

        etudiantRepository.save(etudiant);

        return savedReservation;
    }



    @Override
    @Transactional
    public Reservation annulerReservation(Long cinEtudiant) {

        Reservation reservation = reservationRepository
                .findByEtudiants_CinAndEstValideTrue(cinEtudiant)
                .orElseThrow(() ->
                        new RuntimeException("Aucune reservation valide pour cet etudiant")
                );

        Etudiant etudiant = etudiantRepository.findByCin(cinEtudiant)
                .orElseThrow(() ->
                        new RuntimeException("Etudiant introuvable")
                );

        Chambre chambre = reservation.getChambre();

        if (reservation.getEtudiants() != null) {
            reservation.getEtudiants().remove(etudiant);
        }

        if (etudiant.getReservations() != null) {
            etudiant.getReservations().removeIf(r ->
                    r.getIdReservation().equals(reservation.getIdReservation())
            );
        }

        reservation.setChambre(null);

        if (chambre != null && chambre.getReservations() != null) {
            chambre.getReservations().remove(reservation);
        }

        reservation.setEstValide(false);

        etudiantRepository.save(etudiant);

        return reservationRepository.save(reservation);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Reservation> getReservationParAnneeUniversitaireEtNomUniversite(
            Date anneeUniversite, String nomUniversite) {

        List<Reservation> reservations = reservationRepository.findAll();

        List<Reservation> resultat = new ArrayList<>();

        for (Reservation reservation : reservations) {

            if (reservation.getAnneeUniversitaire() == null
                    || reservation.getChambre() == null) {
                continue;
            }

            Bloc bloc = reservation.getChambre().getBloc();

            if (bloc == null || bloc.getFoyer() == null
                    || bloc.getFoyer().getUniversite() == null) {
                continue;
            }

            String nom = bloc.getFoyer()
                    .getUniversite()
                    .getNomUniversite();

            if (memeAnnee(reservation.getAnneeUniversitaire(), anneeUniversite)
                    && nomUniversite.equalsIgnoreCase(nom)) {

                resultat.add(reservation);
            }
        }

        return resultat;
    }

    @Override
    @Transactional(readOnly = true)
    public List<Chambre> getChambresNonReserveParNomUniversiteEtTypeChambre(
            String nomUniversite, TypeChambre type) {

        List<Bloc> blocs = blocRepository.findAll();

        List<Reservation> reservations = reservationRepository.findAll();

        List<Chambre> resultat = new ArrayList<>();

        Date anneeActuelle = new Date();

        for (Bloc bloc : blocs) {

            if (bloc.getFoyer() == null
                    || bloc.getFoyer().getUniversite() == null) {
                continue;
            }

            String nom = bloc.getFoyer()
                    .getUniversite()
                    .getNomUniversite();

            if (!nomUniversite.equalsIgnoreCase(nom)) {
                continue;
            }

            if (bloc.getChambres() == null) {
                continue;
            }

            for (Chambre chambre : bloc.getChambres()) {

                if (chambre.getTypeC() != type) {
                    continue;
                }

                boolean reservee = false;

                for (Reservation reservation : reservations) {

                    if (reservation.isEstValide()
                            && reservation.getChambre() != null
                            && reservation.getChambre().getIdChambre()
                            .equals(chambre.getIdChambre())
                            && memeAnnee(
                            reservation.getAnneeUniversitaire(),
                            anneeActuelle)) {

                        reservee = true;
                        break;
                    }
                }

                if (!reservee) {
                    resultat.add(chambre);
                }
            }
        }

        return resultat;
    }

    private boolean memeAnnee(Date date1, Date date2) {

        if (date1 == null || date2 == null) {
            return false;
        }

        Calendar cal1 = Calendar.getInstance();
        Calendar cal2 = Calendar.getInstance();

        cal1.setTime(date1);
        cal2.setTime(date2);

        return cal1.get(Calendar.YEAR) == cal2.get(Calendar.YEAR);
    }

}
