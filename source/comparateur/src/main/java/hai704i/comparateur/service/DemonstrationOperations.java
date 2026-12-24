package hai704i.comparateur.service;

import hai704i.comparateur.domaine.*;

import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.Locale;

@Component
@ConditionalOnProperty(
        name = "comparateur.demo-operations",
        havingValue = "true"
)
public class DemonstrationOperations implements ApplicationRunner {

    private final GestionOffres gestionOffres;

    public DemonstrationOperations(
            GestionOffres gestionOffres
    ) {
        this.gestionOffres = gestionOffres;
    }

    @Override
    public void run(ApplicationArguments args) throws Exception {

        String idOffre = "H1:C2:2027-10-01:2027-10-05:2";

        IdentifiantOffre identifiantA1 =
                new IdentifiantOffre("A1", idOffre);

        IdentifiantOffre identifiantA2 =
                new IdentifiantOffre("A2", idOffre);

        System.out.println("\n========================================");
        System.out.println(" TEST DES OPERATIONS DU COMPARATEUR");
        System.out.println("========================================");

        // Consultation de la meme offre via deux agences
        System.out.println("\n--- TEST 1 : Consultation ---");

        OffreComparateur offreA1 =
                gestionOffres.consulter(identifiantA1);

        OffreComparateur offreA2 =
                gestionOffres.consulter(identifiantA2);

        afficherOffre(offreA1);
        afficherOffre(offreA2);

        // Recuperation de la photo
        System.out.println("\n--- TEST 2 : Photo ---");

        PhotoChambre photo =
                gestionOffres.obtenirPhoto(identifiantA2);

        Path destination = Path.of(
                "releves",
                "A6",
                "photo-comparateur-h1.jpg"
        );

        Files.createDirectories(destination.getParent());
        Files.write(destination, photo.contenu());

        System.out.println("Type media : " + photo.typeMedia());
        System.out.println("Taille : " + photo.contenu().length + " octets");
        System.out.println("Fichier : " + destination.toAbsolutePath());

        // Reservation via l'agence A2
        System.out.println("\n--- TEST 3 : Reservation ---");

        DemandeReservation demande = new DemandeReservation(
                identifiantA2,
                LocalDate.of(2027, 10, 1),
                LocalDate.of(2027, 10, 5),
                2,
                "RHANBOURI",
                "Omar",
                "comparateur-reservation-001"
        );

        ConfirmationReservation confirmation =
                gestionOffres.reserver(demande);

        afficherConfirmation(confirmation);

        // Rejeu de la meme reservation
        System.out.println("\n--- TEST 4 : Rejeu idempotent ---");

        ConfirmationReservation rejeu =
                gestionOffres.reserver(demande);

        afficherConfirmation(rejeu);

        System.out.println(
                "Meme reference : " +
                        confirmation.referenceReservation()
                                .equals(rejeu.referenceReservation())
        );

        // Nouvelle demande pour une chambre occupee
        System.out.println("\n--- TEST 5 : Chambre occupee ---");

        DemandeReservation nouvelleDemande =
                new DemandeReservation(
                        identifiantA2,
                        LocalDate.of(2027, 10, 1),
                        LocalDate.of(2027, 10, 5),
                        2,
                        "RHANBOURI",
                        "Mohamed",
                        "comparateur-reservation-002"
                );

        testerEchec(() ->
                gestionOffres.reserver(nouvelleDemande)
        );

        // Consultation d'une offre inexistante
        System.out.println("\n--- TEST 6 : Offre inexistante ---");

        IdentifiantOffre offreInconnue =
                new IdentifiantOffre(
                        "A1",
                        "H1:C99:2027-10-01:2027-10-05:2"
                );

        testerEchec(() ->
                gestionOffres.consulter(offreInconnue)
        );

        System.out.println("\n========================================");
        System.out.println(" FIN DES TESTS");
        System.out.println("========================================");
    }

    private void afficherOffre(OffreComparateur offre) {

        System.out.println(
                "Agence : " + offre.identifiant().idAgence()
        );

        System.out.println("Hotel : " + offre.nomHotel());
        System.out.println("Chambre : " + offre.typeChambre());

        System.out.printf(
                Locale.FRANCE,
                "Prix : %.2f EUR%n%n",
                offre.prixTotalCentimes() / 100.0
        );
    }

    private void afficherConfirmation(
            ConfirmationReservation confirmation
    ) {

        System.out.println(
                "Reference : " + confirmation.referenceReservation()
        );

        System.out.println(
                "Agence : " + confirmation.identifiant().idAgence()
        );

        System.out.println(
                "Hotel : " + confirmation.idHotel()
        );

        System.out.printf(
                Locale.FRANCE,
                "Prix : %.2f EUR%n",
                confirmation.prixTotalCentimes() / 100.0
        );
    }

    private void testerEchec(Runnable operation) {

        try {

            operation.run();

            System.out.println(
                    "ERREUR : operation acceptee alors qu'un refus etait attendu"
            );

        } catch (ExceptionDistante e) {

            System.out.println("Refus recu : " + e.getEchec().cause());
            System.out.println("Message : " + e.getEchec().message());
        }
    }
}