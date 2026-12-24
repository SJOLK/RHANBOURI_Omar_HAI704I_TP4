package hai704i.agence.service;

import hai704i.agence.domaine.EchecHotel;
import hai704i.agence.domaine.OffreAgence;
import hai704i.agence.domaine.RechercheHotel;
import hai704i.agence.domaine.ResultatRecherche;

import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.util.concurrent.TimeUnit;

@Component
@ConditionalOnProperty(
        name = "agence.demo",
        havingValue = "true"
)
public class DemonstrationAgence implements ApplicationRunner {

    private final GestionRecherche gestionRecherche;

    public DemonstrationAgence(
            GestionRecherche gestionRecherche
    ) {
        this.gestionRecherche = gestionRecherche;
    }

    @Override
    public void run(ApplicationArguments args) {

        RechercheHotel recherche = new RechercheHotel(
                LocalDate.of(2027, 8, 1),
                LocalDate.of(2027, 8, 5),
                2,
                null
        );

        System.out.println("\n========================================");
        System.out.println("DEMONSTRATION A4 - DEFAILLANCE PARTIELLE");
        System.out.println("========================================");

        System.out.println("Arrivee : " + recherche.dateArrivee());
        System.out.println("Depart : " + recherche.dateDepart());
        System.out.println("Personnes : " + recherche.nombrePersonnes());

        long debut = System.nanoTime();

        ResultatRecherche resultat =
                gestionRecherche.rechercher(recherche);

        long dureeMs = TimeUnit.NANOSECONDS.toMillis(
                System.nanoTime() - debut
        );

        // Affichage des offres disponibles
        System.out.println("\n--- OFFRES DISPONIBLES ---");

        for (OffreAgence offre : resultat.offres()) {

            System.out.printf(
                    "%s | %s | %s | %.2f EUR%n",
                    offre.idHotel(),
                    offre.nomHotel(),
                    offre.typeChambre(),
                    offre.prixTotalCentimes() / 100.0
            );
        }

        // Affichage des hotels en echec
        System.out.println("\n--- ECHECS DES HOTELS ---");

        for (EchecHotel echec : resultat.echecs()) {

            System.out.printf(
                    "%s | %s | %s | %s%n",
                    echec.idHotel(),
                    echec.cause(),
                    echec.statut(),
                    echec.message()
            );
        }

        // Bilan de la recherche
        System.out.println("\n--- BILAN ---");

        System.out.println(
                "Nombre d'offres : " + resultat.offres().size()
        );

        System.out.println(
                "Nombre d'echecs : " + resultat.echecs().size()
        );

        System.out.println(
                "Duree de recherche : " + dureeMs + " ms"
        );

        System.out.println("========================================\n");
    }
}
