package hai704i.comparateur.service;

import hai704i.comparateur.domaine.*;

import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

@Component
@ConditionalOnProperty(
        name = "comparateur.demo-indisponibilite",
        havingValue = "true"
)
public class DemonstrationIndisponibilite
        implements ApplicationRunner {

    private final GestionOffres gestionOffres;

    public DemonstrationIndisponibilite(
            GestionOffres gestionOffres
    ) {
        this.gestionOffres = gestionOffres;
    }

    @Override
    public void run(ApplicationArguments args) {

        String idOffre =
                "H1:C2:2027-11-01:2027-11-05:2";

        System.out.println("\n========================================");
        System.out.println(" TEST INDISPONIBILITE D'UNE AGENCE");
        System.out.println("========================================");

        testerConsultation(
                new IdentifiantOffre("A2", idOffre)
        );

        testerConsultation(
                new IdentifiantOffre("A1", idOffre)
        );

        System.out.println("\nFin normale du programme");
        System.out.println("========================================");
    }

    private void testerConsultation(
            IdentifiantOffre identifiant
    ) {

        System.out.println(
                "\n--- Consultation via "
                        + identifiant.idAgence() + " ---"
        );

        try {

            OffreComparateur offre =
                    gestionOffres.consulter(identifiant);

            System.out.println("Consultation reussie");
            System.out.println("Hotel : " + offre.nomHotel());
            System.out.println(
                    "Prix : "
                            + offre.prixTotalCentimes() / 100.0
                            + " EUR"
            );

        } catch (ExceptionDistante e) {

            System.out.println(
                    "Echec : " + e.getEchec().cause()
            );

            System.out.println(
                    "Message : " + e.getEchec().message()
            );
        }
    }
}