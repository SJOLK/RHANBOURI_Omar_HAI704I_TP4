package hai704i.comparateur.domaine;

import java.time.LocalDate;

public record OffreComparateur(
        IdentifiantOffre identifiant,
        String idHotel,
        String nomHotel,
        String ville,
        int nombreEtoiles,
        String idChambre,
        String typeChambre,
        int nombreLits,
        LocalDate dateArrivee,
        LocalDate dateDepart,
        int nombrePersonnes,
        long prixTotalCentimes
) {
}