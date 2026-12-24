package hai704i.comparateur.service;

import hai704i.comparateur.domaine.*;

import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.util.Locale;

@Component
@ConditionalOnProperty(
        name = "comparateur.demo",
        havingValue = "true"
)
public class DemonstrationComparateur implements ApplicationRunner {

    private final GestionRecherche gestionRecherche;

    public DemonstrationComparateur(
            GestionRecherche gestionRecherche
    ) {
        this.gestionRecherche = gestionRecherche;
    }

    @Override
    public void run(ApplicationArguments args) {

        RechercheSejour recherche = new RechercheSejour(
                LocalDate.of(2027, 9, 1),
                LocalDate.of(2027, 9, 5),
                2,
                null
        );

        System.out.println("\n========================================");
        System.out.println(" RECHERCHE MULTI-AGENCES");
        System.out.println("========================================");

        System.out.println("Arrivee : " + recherche.dateArrivee());
        System.out.println("Depart : " + recherche.dateDepart());
        System.out.println("Personnes : " + recherche.nombrePersonnes());

        System.out.println("\n--- Reception progressive ---");

        long debut = System.nanoTime();

        ResultatRecherche resultat = gestionRecherche.rechercher(
                recherche,

                offre -> System.out.printf(
                        Locale.FRANCE,
                        "[%d ms] OFFRE | %s | %s | %s | %.2f EUR%n",
                        tempsEcoule(debut),
                        offre.identifiant().idAgence(),
                        offre.idHotel(),
                        offre.typeChambre(),
                        offre.prixTotalCentimes() / 100.0
                ),

                echec -> System.out.printf(
                        "[%d ms] ECHEC | %s | %s | %s | %s%n",
                        tempsEcoule(debut),
                        echec.idAgence(),
                        echec.idHotel() == null
                                ? "-"
                                : echec.idHotel(),
                        echec.cause(),
                        echec.message()
                )
        );

        System.out.println("\n--- Classement final ---");

        int position = 1;

        for (OffreComparateur offre : resultat.offres()) {

            System.out.printf(
                    Locale.FRANCE,
                    "%d. %s | %s | %s | %.2f EUR%n",
                    position++,
                    offre.identifiant().idAgence(),
                    offre.nomHotel(),
                    offre.typeChambre(),
                    offre.prixTotalCentimes() / 100.0
            );
        }

        System.out.println("\n--- Bilan ---");

        System.out.println(
                "Nombre d'offres : " + resultat.offres().size()
        );

        System.out.println(
                "Nombre d'echecs : " + resultat.echecs().size()
        );

        System.out.println(
                "Duree totale : " + tempsEcoule(debut) + " ms"
        );

        System.out.println("========================================");
    }

    private long tempsEcoule(long debut) {
        return (System.nanoTime() - debut) / 1_000_000;
    }
}