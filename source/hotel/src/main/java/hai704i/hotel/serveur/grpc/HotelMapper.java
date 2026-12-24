package hai704i.hotel.serveur.grpc;

import hai704i.hotel.contrat.v1.Adresse;
import hai704i.hotel.contrat.v1.Chambre;
import hai704i.hotel.contrat.v1.Hotel;
import hai704i.hotel.contrat.v1.Offre;
import hai704i.hotel.contrat.v1.Sejour;

import java.time.LocalDate;

public final class HotelMapper {

    private HotelMapper() {
    }

    public static hai704i.hotel.serveur.domaine.Sejour
    versDomaine(Sejour sejour) {

        return new hai704i.hotel.serveur.domaine.Sejour(
                LocalDate.parse(sejour.getDateArrivee()),
                LocalDate.parse(sejour.getDateDepart()),
                sejour.getNombrePersonnes()
        );
    }

    public static Sejour versProto(
            hai704i.hotel.serveur.domaine.Sejour sejour
    ) {
        return Sejour.newBuilder()
                .setDateArrivee(sejour.arrivee().toString())
                .setDateDepart(sejour.depart().toString())
                .setNombrePersonnes(sejour.nombrePersonnes())
                .build();
    }

    public static Hotel versProto(
            hai704i.hotel.serveur.domaine.Hotel hotel
    ) {

        Adresse adresse = Adresse.newBuilder()
                .setPays(hotel.adresse().pays())
                .setVille(hotel.adresse().ville())
                .setRue(hotel.adresse().rue())
                .setNumero(hotel.adresse().numero())
                .build();

        return Hotel.newBuilder()
                .setIdHotel(hotel.id())
                .setNom(hotel.nom())
                .setAdresse(adresse)
                .setNombreEtoiles(hotel.etoiles())
                .build();
    }

    public static Chambre versProto(
            hai704i.hotel.serveur.domaine.Chambre chambre
    ) {

        return Chambre.newBuilder()
                .setIdChambre(chambre.id())
                .setType(chambre.type())
                .setNombreLits(chambre.nombreLits())
                .build();
    }

    public static Offre versProto(
            hai704i.hotel.serveur.domaine.Offre offre
    ) {

        return Offre.newBuilder()
                .setIdOffre(offre.id())
                .setHotel(versProto(offre.hotel()))
                .setChambre(versProto(offre.chambre()))
                .setSejour(versProto(offre.sejour()))
                .setPrixTotalCentimes(offre.prixTotalCentimes())
                .setPetitDejeunerInclus(true)
                .build();
    }
}