package hai704i.hotel.serveur.domaine;

public record Offre(
        String id,
        Hotel hotel,
        Chambre chambre,
        Sejour sejour,
        long prixTotalCentimes
) {
}