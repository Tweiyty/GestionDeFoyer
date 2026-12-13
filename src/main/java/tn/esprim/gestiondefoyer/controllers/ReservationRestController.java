package tn.esprim.gestiondefoyer.controllers;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import tn.esprim.gestiondefoyer.entity.Reservation;
import tn.esprim.gestiondefoyer.services.IReservationService;
import tn.esprim.gestiondefoyer.entity.Chambre;
import tn.esprim.gestiondefoyer.entity.TypeChambre;
import org.springframework.format.annotation.DateTimeFormat;
import java.util.Date;

import java.util.List;

@RestController
@RequestMapping("/reservations")
public class ReservationRestController {

    @Autowired
    private IReservationService reservationService;

    @PostMapping
    public ResponseEntity<Reservation> ajouter(
            @RequestBody Reservation reservation) {
        return ResponseEntity.ok(reservationService.save(reservation));
    }

    @GetMapping
    public ResponseEntity<List<Reservation>> getAll() {
        return ResponseEntity.ok(reservationService.findAll());
    }

    @GetMapping("/{id}")
    public ResponseEntity<Reservation> getById(@PathVariable Long id) {
        return reservationService.findById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PutMapping("/{id}")
    public ResponseEntity<Reservation> modifier(
            @PathVariable Long id,
            @RequestBody Reservation reservation) {
        try {
            return ResponseEntity.ok(
                    reservationService.update(id, reservation)
            );
        } catch (RuntimeException e) {
            return ResponseEntity.notFound().build();
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> supprimer(@PathVariable Long id) {
        if (reservationService.findById(id).isEmpty()) {
            return ResponseEntity.notFound().build();
        }
        reservationService.deleteById(id);
        return ResponseEntity.noContent().build();
    }

    // 1. Ajouter une reservation
    @PostMapping("/ajouter")
    public ResponseEntity<Reservation> ajouterReservation(
            @RequestParam Long idBloc,
            @RequestParam Long cinEtudiant) {

        return ResponseEntity.ok(
                reservationService.ajouterReservation(idBloc, cinEtudiant)
        );
    }

    // 2. Annuler une reservation
    @PutMapping("/annuler")
    public ResponseEntity<Reservation> annulerReservation(
            @RequestParam Long cinEtudiant) {

        return ResponseEntity.ok(
                reservationService.annulerReservation(cinEtudiant)
        );
    }

    // 3. Reservations par annee et universite
    @GetMapping("/universite")
    public ResponseEntity<List<Reservation>>
    getReservationParAnneeUniversitaireEtNomUniversite(
            @RequestParam
            @DateTimeFormat(pattern = "yyyy-MM-dd")
            Date anneeUniversite,

            @RequestParam String nomUniversite) {

        return ResponseEntity.ok(
                reservationService
                        .getReservationParAnneeUniversitaireEtNomUniversite(
                                anneeUniversite, nomUniversite
                        )
        );
    }

    // 4. Chambres non reservees
    @GetMapping("/chambres-non-reservees")
    public ResponseEntity<List<Chambre>>
    getChambresNonReserveParNomUniversiteEtTypeChambre(
            @RequestParam String nomUniversite,
            @RequestParam TypeChambre type) {

        return ResponseEntity.ok(
                reservationService
                        .getChambresNonReserveParNomUniversiteEtTypeChambre(
                                nomUniversite, type
                        )
        );
    }

}