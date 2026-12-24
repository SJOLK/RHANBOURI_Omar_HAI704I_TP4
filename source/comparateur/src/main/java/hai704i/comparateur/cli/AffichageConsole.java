package hai704i.comparateur.cli;

import hai704i.comparateur.domaine.*;

import java.math.BigDecimal;
import java.util.List;
import java.util.Locale;

public class AffichageConsole {

    // Affichage du menu principal
    public void afficherMenu() {

        System.out.println("\n========================================");
        System.out.println("    COMPARATEUR D'OFFRES HOTELIERES");
        System.out.println("========================================");

        System.out.println("1. Rechercher des offres");
        System.out.println("2. Afficher les offres classees");
        System.out.println("3. Consulter une offre");
        System.out.println("4. Recuperer la photo d'une chambre");
        System.out.println("5. Reserver une offre");
        System.out.println("6. Rejouer la derniere reservation");
        System.out.println("0. Quitter");

        System.out.println("========================================");
    }

    // Affichage progressif d'une offre recue
    public void afficherOffreRecue(OffreComparateur offre) {

        System.out.printf(
                "[OFFRE] %s | %s | %s | %s%n",
                offre.identifiant().idAgence(),
                offre.nomHotel(),
                offre.typeChambre(),
                formaterPrix(offre.prixTotalCentimes())
        );
    }

    // Affichage d'un echec distant
    public void afficherEchec(EchecDistant echec) {

        String origine = echec.idAgence();

        if (echec.idHotel() != null) {
            origine += " / " + echec.idHotel();
        }

        System.out.printf(
                "[ECHEC] %s | %s | %s%n",
                origine,
                echec.cause(),
                echec.message()
        );
    }

    // Affichage du classement des offres
    public void afficherClassement(
            List<OffreComparateur> offres
    ) {

        System.out.println("\n--- CLASSEMENT DES OFFRES ---");

        if (offres.isEmpty()) {
            System.out.println("Aucune offre disponible.");
            return;
        }

        System.out.printf(
                "%-4s %-8s %-25s %-12s %12s%n",
                "N°", "Agence", "Hotel", "Chambre", "Prix"
        );

        System.out.println(
                "----------------------------------------------------------------"
        );

        for (int i = 0; i < offres.size(); i++) {

            OffreComparateur offre = offres.get(i);

            System.out.printf(
                    "%-4d %-8s %-25s %-12s %12s%n",
                    i + 1,
                    offre.identifiant().idAgence(),
                    offre.nomHotel(),
                    offre.typeChambre(),
                    formaterPrix(offre.prixTotalCentimes())
            );
        }
    }

    // Affichage du bilan de la recherche
    public void afficherBilan(ResultatRecherche resultat) {

        System.out.println("\n--- BILAN DE LA RECHERCHE ---");

        System.out.println(
                "Nombre d'offres : " + resultat.offres().size()
        );

        System.out.println(
                "Nombre d'echecs : " + resultat.echecs().size()
        );

        if (!resultat.echecs().isEmpty()) {
            System.out.println(
                    "Certains services n'ont pas pu repondre correctement."
            );
        }
    }

    // Affichage des details d'une offre
    public void afficherDetails(OffreComparateur offre) {

        System.out.println("\n--- DETAILS DE L'OFFRE ---");

        System.out.println("Agence : " + offre.identifiant().idAgence());
        System.out.println("Identifiant : " + offre.identifiant().idOffre());
        System.out.println("Hotel : " + offre.nomHotel());
        System.out.println("Ville : " + offre.ville());
        System.out.println("Etoiles : " + offre.nombreEtoiles());
        System.out.println("Chambre : " + offre.typeChambre());
        System.out.println("Nombre de lits : " + offre.nombreLits());
        System.out.println("Arrivee : " + offre.dateArrivee());
        System.out.println("Depart : " + offre.dateDepart());
        System.out.println("Personnes : " + offre.nombrePersonnes());

        System.out.println(
                "Prix total : " + formaterPrix(offre.prixTotalCentimes())
        );
    }

    // Affichage de la confirmation de reservation
    public void afficherConfirmation(
            ConfirmationReservation confirmation
    ) {

        System.out.println("\n--- RESERVATION CONFIRMEE ---");

        System.out.println(
                "Reference : " + confirmation.referenceReservation()
        );

        System.out.println(
                "Agence : " + confirmation.identifiant().idAgence()
        );

        System.out.println("Hotel : " + confirmation.idHotel());
        System.out.println("Arrivee : " + confirmation.dateArrivee());
        System.out.println("Depart : " + confirmation.dateDepart());
        System.out.println("Personnes : " + confirmation.nombrePersonnes());

        System.out.println(
                "Prix total : "
                        + formaterPrix(confirmation.prixTotalCentimes())
        );
    }

    // Affichage d'un message d'erreur
    public void afficherErreur(String message) {

        System.out.println("[ERREUR] " + message);
    }

    // Presentation des prix en euros
    public String formaterPrix(long centimes) {

        return String.format(
                Locale.FRANCE,
                "%.2f EUR",
                BigDecimal.valueOf(centimes, 2)
        );
    }
}