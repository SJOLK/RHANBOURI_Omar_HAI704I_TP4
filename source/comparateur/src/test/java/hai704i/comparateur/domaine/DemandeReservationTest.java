package hai704i.comparateur.domaine;

import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

class DemandeReservationTest {

    private final IdentifiantOffre identifiant =
            new IdentifiantOffre("A1", "H1:C2:2028-01-01:2028-01-05:2");

    private final LocalDate arrivee = LocalDate.of(2028, 1, 1);
    private final LocalDate depart = LocalDate.of(2028, 1, 5);

    @Test
    void accepteUneReservationValide() {
        DemandeReservation demande = new DemandeReservation(
                identifiant, arrivee, depart, 2,
                "RHANBOURI", "Omar", "reservation-test-001"
        );

        assertEquals(identifiant, demande.identifiant());
        assertEquals(arrivee, demande.dateArrivee());
        assertEquals(depart, demande.dateDepart());
        assertEquals(2, demande.nombrePersonnes());
        assertEquals("RHANBOURI", demande.nomClient());
        assertEquals("Omar", demande.prenomClient());
        assertEquals("reservation-test-001", demande.cleIdempotence());
    }

    @Test
    void refuseUnIdentifiantManquant() {
        assertThrows(IllegalArgumentException.class,
                () -> new DemandeReservation(
                        null, arrivee, depart, 2,
                        "RHANBOURI", "Omar", "cle-test"
                ));
    }

    @Test
    void refuseLesDatesInversees() {
        assertThrows(IllegalArgumentException.class,
                () -> new DemandeReservation(
                        identifiant, depart, arrivee, 2,
                        "RHANBOURI", "Omar", "cle-test"
                ));
    }

    @Test
    void refuseUnNombreDePersonnesInvalide() {
        assertThrows(IllegalArgumentException.class,
                () -> new DemandeReservation(
                        identifiant, arrivee, depart, 0,
                        "RHANBOURI", "Omar", "cle-test"
                ));
    }

    @Test
    void refuseUnNomVide() {
        assertThrows(IllegalArgumentException.class,
                () -> new DemandeReservation(
                        identifiant, arrivee, depart, 2,
                        "", "Omar", "cle-test"
                ));
    }

    @Test
    void refuseUnPrenomVide() {
        assertThrows(IllegalArgumentException.class,
                () -> new DemandeReservation(
                        identifiant, arrivee, depart, 2,
                        "RHANBOURI", "", "cle-test"
                ));
    }

    @Test
    void refuseUneCleIdempotenceVide() {
        assertThrows(IllegalArgumentException.class,
                () -> new DemandeReservation(
                        identifiant, arrivee, depart, 2,
                        "RHANBOURI", "Omar", ""
                ));
    }

    @Test
    void refuseUneCleIdempotenceManquante() {
        assertThrows(IllegalArgumentException.class,
                () -> new DemandeReservation(
                        identifiant, arrivee, depart, 2,
                        "RHANBOURI", "Omar", null
                ));
    }
}