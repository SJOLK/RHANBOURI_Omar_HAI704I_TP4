package hai704i.agence.domaine;

public record ReservationAgence(
        String referenceReservation,
        String idOffre,
        String idHotel,
        String dateArrivee,
        String dateDepart,
        int nombrePersonnes,
        long prixTotalCentimes
) {
}
