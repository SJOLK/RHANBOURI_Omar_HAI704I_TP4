package hai704i.comparateur.service;

import hai704i.comparateur.domaine.IdentifiantOffre;
import hai704i.comparateur.domaine.OffreComparateur;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class ClassementOffresTest {

    private final ClassementOffres classement = new ClassementOffres();

    private OffreComparateur creerOffre(
            String idAgence, String idOffre, long prix) {

        return new OffreComparateur(
                new IdentifiantOffre(idAgence, idOffre),
                "H1",
                "Hotel Mediterranee",
                "Montpellier",
                4,
                "C2",
                "Double",
                2,
                LocalDate.of(2028, 1, 1),
                LocalDate.of(2028, 1, 5),
                2,
                prix
        );
    }

    @Test
    void classeLesOffresParPrixCroissant() {
        OffreComparateur offre1 = creerOffre("A1", "O1", 32400);
        OffreComparateur offre2 = creerOffre("A2", "O2", 28800);
        OffreComparateur offre3 = creerOffre("A1", "O3", 27200);

        List<OffreComparateur> resultat =
                classement.classer(List.of(offre1, offre2, offre3));

        assertEquals(List.of(offre3, offre2, offre1), resultat);
    }

    @Test
    void conserveLesOffresDeDeuxAgencesPourLaMemeChambre() {
        OffreComparateur offre1 = creerOffre("A1", "O1", 32400);
        OffreComparateur offre2 = creerOffre("A2", "O1", 28800);

        List<OffreComparateur> resultat =
                classement.classer(List.of(offre1, offre2));

        assertEquals(2, resultat.size());
        assertEquals(offre2, resultat.get(0));
        assertEquals(offre1, resultat.get(1));
    }

    @Test
    void departageLesPrixIdentiquesParAgence() {
        OffreComparateur offre1 = creerOffre("A2", "O1", 30000);
        OffreComparateur offre2 = creerOffre("A1", "O1", 30000);

        List<OffreComparateur> resultat =
                classement.classer(List.of(offre1, offre2));

        assertEquals(List.of(offre2, offre1), resultat);
    }

    @Test
    void departageLesPrixIdentiquesParIdentifiant() {
        OffreComparateur offre1 = creerOffre("A1", "O2", 30000);
        OffreComparateur offre2 = creerOffre("A1", "O1", 30000);

        List<OffreComparateur> resultat =
                classement.classer(List.of(offre1, offre2));

        assertEquals(List.of(offre2, offre1), resultat);
    }

    @Test
    void accepteUneListeVide() {
        assertTrue(classement.classer(List.of()).isEmpty());
    }

    @Test
    void accepteUneSeuleOffre() {
        OffreComparateur offre = creerOffre("A1", "O1", 30000);

        assertEquals(
                List.of(offre),
                classement.classer(List.of(offre))
        );
    }
}