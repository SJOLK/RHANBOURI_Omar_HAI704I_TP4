package hai704i.comparateur.domaine;

import java.time.LocalDate;

public record ConfirmationReservation(
        String referenceReservation,
        IdentifiantOffre identifiant,
        String idHotel,
        LocalDate dateArrivee,
        LocalDate dateDepart,
        int nombrePersonnes,
        long prixTotalCentimes
) {
}