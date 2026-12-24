package hai704i.comparateur.domaine;

import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

class RechercheSejourTest {

    private final LocalDate arrivee = LocalDate.of(2028, 1, 1);
    private final LocalDate depart = LocalDate.of(2028, 1, 5);

    @Test
    void accepteUnSejourValide() {
        RechercheSejour recherche =
                new RechercheSejour(arrivee, depart, 2, 30000L);

        assertEquals(arrivee, recherche.dateArrivee());
        assertEquals(depart, recherche.dateDepart());
        assertEquals(2, recherche.nombrePersonnes());
        assertEquals(30000L, recherche.prixMaxCentimes());
    }

    @Test
    void accepteUnSejourSansBudget() {
        RechercheSejour recherche =
                new RechercheSejour(arrivee, depart, 2, null);

        assertNull(recherche.prixMaxCentimes());
    }

    @Test
    void refuseLesDatesInversees() {
        assertThrows(IllegalArgumentException.class,
                () -> new RechercheSejour(depart, arrivee, 2, null));
    }

    @Test
    void refuseUnSejourSansNuitee() {
        assertThrows(IllegalArgumentException.class,
                () -> new RechercheSejour(arrivee, arrivee, 2, null));
    }

    @Test
    void refuseUnNombreDePersonnesNul() {
        assertThrows(IllegalArgumentException.class,
                () -> new RechercheSejour(arrivee, depart, 0, null));
    }

    @Test
    void refuseUnNombreDePersonnesNegatif() {
        assertThrows(IllegalArgumentException.class,
                () -> new RechercheSejour(arrivee, depart, -2, null));
    }

    @Test
    void refuseUnBudgetNegatif() {
        assertThrows(IllegalArgumentException.class,
                () -> new RechercheSejour(arrivee, depart, 2, -100L));
    }

    @Test
    void refuseUneDateManquante() {
        assertThrows(IllegalArgumentException.class,
                () -> new RechercheSejour(null, depart, 2, null));
    }
}