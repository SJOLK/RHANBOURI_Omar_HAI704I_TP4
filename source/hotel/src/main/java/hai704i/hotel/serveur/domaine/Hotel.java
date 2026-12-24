package hai704i.hotel.serveur.domaine;

import java.util.List;

public record Hotel(
        String id,
        String nom,
        Adresse adresse,
        int etoiles,
        List<Chambre> chambres
) {
    public Hotel {
        chambres = List.copyOf(chambres);
    }
}