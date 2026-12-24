package hai704i.agence.grpc;

import hai704i.agence.contrat.v1.*;
import hai704i.agence.domaine.OffreAgence;

public final class AgenceMapper {

    private AgenceMapper() {
    }

    // Conversion d'une offre de l'agence
    public static Offre versProto(
            String idAgence,
            OffreAgence offre
    ) {

        Sejour sejour = Sejour.newBuilder()
                .setDateArrivee(offre.dateArrivee())
                .setDateDepart(offre.dateDepart())
                .setNombrePersonnes(offre.nombrePersonnes())
                .build();

        return Offre.newBuilder()
                .setIdOffre(offre.idOffre())
                .setIdAgence(idAgence)
                .setIdHotel(offre.idHotel())
                .setNomHotel(offre.nomHotel())
                .setVille(offre.ville())
                .setNombreEtoiles(offre.nombreEtoiles())
                .setIdChambre(offre.idChambre())
                .setTypeChambre(offre.typeChambre())
                .setNombreLits(offre.nombreLits())
                .setSejour(sejour)
                .setPrixTotalCentimes(
                        offre.prixTotalCentimes()
                )
                .build();
    }

    // Conversion d'un echec d'hotel
    public static EchecHotel versProto(
            hai704i.agence.domaine.EchecHotel echec
    ) {

        return EchecHotel.newBuilder()
                .setIdHotel(echec.idHotel())
                .setCause(
                        CauseEchec.valueOf(
                                echec.cause().name()
                        )
                )
                .setMessage(echec.message())
                .build();
    }
}
