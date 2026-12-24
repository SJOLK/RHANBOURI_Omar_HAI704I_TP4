package hai704i.comparateur.cli;

import hai704i.comparateur.domaine.*;
import hai704i.comparateur.service.GestionOffres;
import hai704i.comparateur.service.GestionRecherche;

import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Scanner;
import java.util.UUID;

@Component
@ConditionalOnProperty(
        name = "comparateur.cli",
        havingValue = "true"
)
public class InterfaceComparateur implements ApplicationRunner {

    private final GestionRecherche gestionRecherche;
    private final GestionOffres gestionOffres;

    private final SaisieConsole saisie =
            new SaisieConsole(new Scanner(System.in));

    private final AffichageConsole affichage =
            new AffichageConsole();

    private List<OffreComparateur> offres = List.of();

    private DemandeReservation derniereReservation;

    public InterfaceComparateur(
            GestionRecherche gestionRecherche,
            GestionOffres gestionOffres
    ) {
        this.gestionRecherche = gestionRecherche;
        this.gestionOffres = gestionOffres;
    }

    // Execution du menu principal
    @Override
    public void run(ApplicationArguments args) {

        boolean continuer = true;

        while (continuer) {

            try {

                affichage.afficherMenu();

                int choix = saisie.lireEntier(
                        "Votre choix : ", 0, 6
                );

                switch (choix) {

                    case 1 -> rechercher();
                    case 2 -> affichage.afficherClassement(offres);
                    case 3 -> consulter();
                    case 4 -> obtenirPhoto();
                    case 5 -> reserver();
                    case 6 -> rejouerReservation();
                    case 0 -> continuer = false;
                }

            } catch (ExceptionDistante e) {

                affichage.afficherEchec(e.getEchec());

            } catch (IllegalArgumentException | IOException e) {

                affichage.afficherErreur(e.getMessage());

            } catch (NoSuchElementException e) {

                continuer = false;
            }
        }

        System.out.println("\nFermeture du comparateur.");
    }

    // Recherche multi-agences
    private void rechercher() {

        System.out.println("\n--- NOUVELLE RECHERCHE ---");

        LocalDate arrivee = saisie.lireDate(
                "Date d'arrivee (AAAA-MM-JJ) : "
        );

        LocalDate depart = saisie.lireDate(
                "Date de depart (AAAA-MM-JJ) : "
        );

        int personnes = saisie.lireEntier(
                "Nombre de personnes : ",
                1,
                Integer.MAX_VALUE
        );

        Long budget = saisie.lireBudget(
                "Budget maximal en EUR (vide = aucun) : "
        );

        RechercheSejour recherche = new RechercheSejour(
                arrivee,
                depart,
                personnes,
                budget
        );

        System.out.println("\n--- RECEPTION PROGRESSIVE ---");

        offres = List.of();

        ResultatRecherche resultat =
                gestionRecherche.rechercher(
                        recherche,
                        affichage::afficherOffreRecue,
                        affichage::afficherEchec
                );

        offres = resultat.offres();

        affichage.afficherClassement(offres);
        affichage.afficherBilan(resultat);
    }

    // Selection d'une offre dans le classement
    private OffreComparateur selectionnerOffre() {

        if (offres.isEmpty()) {

            throw new IllegalArgumentException(
                    "Aucune offre disponible. Effectuez une recherche."
            );
        }

        affichage.afficherClassement(offres);

        int numero = saisie.lireEntier(
                "Numero de l'offre : ",
                1,
                offres.size()
        );

        return offres.get(numero - 1);
    }

    // Consultation des details d'une offre
    private void consulter() {

        OffreComparateur selection = selectionnerOffre();

        OffreComparateur offre = gestionOffres.consulter(
                selection.identifiant()
        );

        affichage.afficherDetails(offre);
    }

    // Enregistrement de la photo d'une chambre
    private void obtenirPhoto() throws IOException {

        OffreComparateur selection = selectionnerOffre();

        PhotoChambre photo = gestionOffres.obtenirPhoto(
                selection.identifiant()
        );

        String extension = switch (photo.typeMedia()) {

            case "image/jpeg" -> ".jpg";
            case "image/png" -> ".png";
            default -> ".bin";
        };

        Path dossier = Path.of("photos-reçues");

        Files.createDirectories(dossier);

        String nomFichier =
                selection.identifiant().idAgence()
                        + "-"
                        + selection.idHotel()
                        + "-"
                        + selection.idChambre()
                        + extension;

        Path destination = dossier.resolve(nomFichier);

        Files.write(destination, photo.contenu());

        System.out.println("\nPhoto recue avec succes.");
        System.out.println("Type : " + photo.typeMedia());
        System.out.println(
                "Taille : " + photo.contenu().length + " octets"
        );
        System.out.println(
                "Fichier : " + destination.toAbsolutePath()
        );
    }

    // Creation d'une nouvelle reservation
    private void reserver() {

        OffreComparateur selection = selectionnerOffre();

        OffreComparateur offre = gestionOffres.consulter(
                selection.identifiant()
        );

        affichage.afficherDetails(offre);

        String nom = saisie.lireTexte("Nom du client : ");
        String prenom = saisie.lireTexte("Prenom du client : ");

        if (!saisie.confirmer("Confirmer la reservation")) {

            System.out.println("Reservation annulee.");
            return;
        }

        DemandeReservation demande = new DemandeReservation(
                offre.identifiant(),
                offre.dateArrivee(),
                offre.dateDepart(),
                offre.nombrePersonnes(),
                nom,
                prenom,
                UUID.randomUUID().toString()
        );

        // Conservation de la demande avant son envoi
        derniereReservation = demande;

        ConfirmationReservation confirmation =
                gestionOffres.reserver(demande);

        affichage.afficherConfirmation(confirmation);

        System.out.println(
                "Effectuez une nouvelle recherche pour actualiser les offres."
        );
    }

    // Rejeu de la derniere demande de reservation
    private void rejouerReservation() {

        if (derniereReservation == null) {

            throw new IllegalArgumentException(
                    "Aucune reservation a rejouer."
            );
        }

        System.out.println("\n--- REJEU DE LA RESERVATION ---");

        System.out.println(
                "Agence : "
                        + derniereReservation.identifiant().idAgence()
        );

        System.out.println(
                "Cle d'idempotence : "
                        + derniereReservation.cleIdempotence()
        );

        ConfirmationReservation confirmation =
                gestionOffres.reserver(derniereReservation);

        affichage.afficherConfirmation(confirmation);
    }
}