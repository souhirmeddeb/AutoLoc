
package tn.esprit.autoloc.service;

import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import tn.esprit.autoloc.domain.Contrat;
import tn.esprit.autoloc.repository.IContratRepository;

import java.time.LocalDate;
import java.util.List;

@Service
public class ContratSchedulerService {

    private final IContratRepository contratRepository;

    public ContratSchedulerService(
            IContratRepository contratRepository) {
        this.contratRepository = contratRepository;
    }

    // Exécution tous les jours à 07h00
    @Scheduled(cron = "0 0 7 * * *", zone = "Africa/Tunis")
    public void verifierContratsProchesEcheance() {


        LocalDate aujourdHui = LocalDate.now();
        LocalDate dateLimite = aujourdHui.plusDays(2);

        List<Contrat> contrats = contratRepository.findAll();

        for (Contrat contrat : contrats) {

            if (contrat.getReservation() != null
                    && contrat.getReservation().getDateFin() != null) {

                LocalDate dateFin =
                        contrat.getReservation().getDateFin();

                if (!dateFin.isBefore(aujourdHui)
                        && !dateFin.isAfter(dateLimite)) {

                    System.out.println(
                            "ALERTE : Contrat ID "
                                    + contrat.getIdContrat()
                                    + " arrive à échéance le "
                                    + dateFin
                    );
                }
            }
        }
    }
}
