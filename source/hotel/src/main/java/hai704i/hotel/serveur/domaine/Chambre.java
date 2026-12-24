package hai704i.hotel.serveur.domaine;

public record Chambre(
        String id,
        String type,
        int nombreLits,
        long prixNuitCentimes,
        String photo
) {
}