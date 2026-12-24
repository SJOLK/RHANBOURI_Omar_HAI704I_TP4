package hai704i.agence.domaine;

public record OffreAgence(
        String idOffre,
        String idHotel,
        String nomHotel,
        String ville,
        int nombreEtoiles,
        String idChambre,
        String typeChambre,
        int nombreLits,
        String dateArrivee,
        String dateDepart,
        int nombrePersonnes,
        long prixTotalCentimes
) {
}
