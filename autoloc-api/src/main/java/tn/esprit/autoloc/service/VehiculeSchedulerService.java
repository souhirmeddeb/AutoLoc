
package tn.esprit.autoloc.service;

import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import tn.esprit.autoloc.domain.Reservation;
import tn.esprit.autoloc.domain.Vehicule;
import tn.esprit.autoloc.domain.StatutReservation;
import tn.esprit.autoloc.domain.StatutVehicule;

import tn.esprit.autoloc.repository.IReservationRepository;
import tn.esprit.autoloc.repository.IVehiculeRepository;

import java.time.LocalDate;

@Service
public class VehiculeSchedulerService {

    private final IReservationRepository reservationRepository;
    private final IVehiculeRepository vehiculeRepository;

    public VehiculeSchedulerService(
            IReservationRepository reservationRepository,
            IVehiculeRepository vehiculeRepository) {

        this.reservationRepository = reservationRepository;
        this.vehiculeRepository = vehiculeRepository;
    }
    @Scheduled(cron = "0 0 1 * * *", zone = "Africa/Tunis")

    @Transactional
    public void terminerLocations() {


        LocalDate aujourdHui = LocalDate.now();

        for (Reservation reservation : reservationRepository.findAll()) {

            if (reservation.getStatut() == StatutReservation.CONFIRMEE
                    && !reservation.getDateFin().isAfter(aujourdHui)) {

                reservation.setStatut(StatutReservation.TERMINEE);
                reservationRepository.save(reservation);

                Vehicule vehicule = reservation.getVehicule();

                if (vehicule != null) {
                    vehicule.setStatut(StatutVehicule.DISPONIBLE);
                    vehiculeRepository.save(vehicule);

                    System.out.println(
                            "Location terminée : véhicule "
                                    + vehicule.getImmatriculation()
                                    + " est maintenant DISPONIBLE."
                    );
                }
            }
        }
    }
}
