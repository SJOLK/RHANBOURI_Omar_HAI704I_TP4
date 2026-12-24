package hai704i.agence.service;

import hai704i.agence.domaine.EchecHotel;
import hai704i.agence.domaine.ExceptionHotel;
import hai704i.agence.grpc.ClientHotel;
import hai704i.hotel.contrat.v1.*;

import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

@Component
@ConditionalOnProperty(
        name = "agence.demo-refus",
        havingValue = "true"
)
public class DemonstrationRefusMetier implements ApplicationRunner {

    private final ClientHotel clientHotel;

    public DemonstrationRefusMetier(ClientHotel clientHotel) {
        this.clientHotel = clientHotel;
    }

    @Override
    public void run(ApplicationArguments args) {

        System.out.println("\n========================================");
        System.out.println("DEMONSTRATION A4 - REFUS METIER");
        System.out.println("========================================");

        // Test 1 : consultation d'une offre inexistante
        tester("Offre inexistante", () ->
                clientHotel.consulterOffre(
                        "H1",
                        ConsulterOffreRequest.newBuilder()
                                .setIdOffre("C99:2027-07-01:2027-07-05:2")
                                .build()
                )
        );

        // Test 2 : recherche avec des dates invalides
        tester("Demande invalide", () ->
                clientHotel.rechercherOffres(
                        "H1",
                        RechercherOffresRequest.newBuilder()
                                .setSejour(Sejour.newBuilder()
                                        .setDateArrivee("2027-08-05")
                                        .setDateDepart("2027-08-01")
                                        .setNombrePersonnes(2)
                                        .build())
                                .build()
                )
        );

        // Test 3 : reservation d'une chambre deja occupee
        tester("Chambre deja reservee", () ->
                clientHotel.reserver(
                        "H1",
                        ReserverRequest.newBuilder()
                                .setIdOffre("C2:2027-07-01:2027-07-05:2")
                                .setSejour(Sejour.newBuilder()
                                        .setDateArrivee("2027-07-01")
                                        .setDateDepart("2027-07-05")
                                        .setNombrePersonnes(2)
                                        .build())
                                .setNomClient("TEST")
                                .setPrenomClient("Agence")
                                .setCleIdempotence("test-a4-refus-001")
                                .build()
                )
        );

        // Test 4 : appel vers un hotel arrete
        tester("Hotel injoignable", () ->
                clientHotel.consulterOffre(
                        "H3",
                        ConsulterOffreRequest.newBuilder()
                                .setIdOffre("C2:2027-08-01:2027-08-05:2")
                                .build()
                )
        );

        System.out.println("\n========================================");
    }

    private void tester(String titre, Runnable appel) {

        System.out.println("\n--- " + titre + " ---");

        try {
            appel.run();
            System.out.println("SUCCES INATTENDU");

        } catch (ExceptionHotel e) {

            EchecHotel echec = e.getEchec();

            System.out.println("Hotel : " + echec.idHotel());
            System.out.println("Cause : " + echec.cause());
            System.out.println("Statut : " + echec.statut());
            System.out.println("Message : " + echec.message());
        }
    }
}
