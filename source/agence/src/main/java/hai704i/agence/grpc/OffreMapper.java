package hai704i.agence.grpc;

import hai704i.agence.domaine.OffreAgence;
import hai704i.hotel.contrat.v1.Offre;

public final class OffreMapper {

    private OffreMapper() {
    }

    // Conversion d'une offre distante en offre de l'agence
    public static OffreAgence versDomaine(
            String idHotel,
            Offre offre
    ) {

        return new OffreAgence(
                idHotel + ":" + offre.getIdOffre(),
                idHotel,
                offre.getHotel().getNom(),
                offre.getHotel().getAdresse().getVille(),
                offre.getHotel().getNombreEtoiles(),
                offre.getChambre().getIdChambre(),
                offre.getChambre().getType(),
                offre.getChambre().getNombreLits(),
                offre.getSejour().getDateArrivee(),
                offre.getSejour().getDateDepart(),
                offre.getSejour().getNombrePersonnes(),
                offre.getPrixTotalCentimes()
        );
    }
}
