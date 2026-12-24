package hai704i.comparateur.grpc;

import hai704i.agence.contrat.v1.*;
import hai704i.comparateur.domaine.*;

import java.time.LocalDate;

public final class AgenceMapper {

    private AgenceMapper() {
    }

    // Conversion des criteres de recherche
    public static RechercherOffresRequest versProto(
            RechercheSejour recherche
    ) {

        Sejour sejour = Sejour.newBuilder()
                .setDateArrivee(recherche.dateArrivee().toString())
                .setDateDepart(recherche.dateDepart().toString())
                .setNombrePersonnes(recherche.nombrePersonnes())
                .build();

        RechercherOffresRequest.Builder builder =
                RechercherOffresRequest.newBuilder()
                        .setSejour(sejour);

        if (recherche.prixMaxCentimes() != null) {
            builder.setPrixMaxCentimes(
                    recherche.prixMaxCentimes()
            );
        }

        return builder.build();
    }

    // Conversion des offres recues
    public static OffreComparateur versDomaine(
            String idAgence,
            Offre offre
    ) {

        return new OffreComparateur(
                new IdentifiantOffre(
                        idAgence,
                        offre.getIdOffre()
                ),
                offre.getIdHotel(),
                offre.getNomHotel(),
                offre.getVille(),
                offre.getNombreEtoiles(),
                offre.getIdChambre(),
                offre.getTypeChambre(),
                offre.getNombreLits(),
                LocalDate.parse(
                        offre.getSejour().getDateArrivee()
                ),
                LocalDate.parse(
                        offre.getSejour().getDateDepart()
                ),
                offre.getSejour().getNombrePersonnes(),
                offre.getPrixTotalCentimes()
        );
    }

    // Conversion des echecs des hotels
    public static EchecDistant versDomaine(
            String idAgence,
            EchecHotel echec
    ) {

        hai704i.comparateur.domaine.CauseEchec cause;

        try {
            cause = hai704i.comparateur.domaine.CauseEchec
                    .valueOf(echec.getCause().name());

        } catch (IllegalArgumentException e) {
            cause = hai704i.comparateur.domaine.CauseEchec
                    .ERREUR_DISTANTE_INCONNUE;
        }

        return new EchecDistant(
                idAgence,
                echec.getIdHotel(),
                cause,
                echec.getMessage()
        );
    }
    // Conversion de la demande de consultation
    public static ConsulterOffreRequest versConsultationProto(
            IdentifiantOffre identifiant
    ) {
        return ConsulterOffreRequest.newBuilder()
                .setIdOffre(identifiant.idOffre())
                .build();
    }

    // Conversion de la demande de photo
    public static ObtenirPhotoRequest versPhotoProto(
            IdentifiantOffre identifiant
    ) {
        return ObtenirPhotoRequest.newBuilder()
                .setIdOffre(identifiant.idOffre())
                .build();
    }

    // Conversion de la photo recue
    public static PhotoChambre versDomaine(
            ObtenirPhotoResponse response
    ) {
        return new PhotoChambre(
                response.getContenu().toByteArray(),
                response.getTypeMedia()
        );
    }

    // Conversion de la demande de reservation
    public static ReserverRequest versProto(
            DemandeReservation demande
    ) {

        Sejour sejour = Sejour.newBuilder()
                .setDateArrivee(demande.dateArrivee().toString())
                .setDateDepart(demande.dateDepart().toString())
                .setNombrePersonnes(demande.nombrePersonnes())
                .build();

        return ReserverRequest.newBuilder()
                .setIdOffre(demande.identifiant().idOffre())
                .setSejour(sejour)
                .setNomClient(demande.nomClient())
                .setPrenomClient(demande.prenomClient())
                .setCleIdempotence(demande.cleIdempotence())
                .build();
    }

    // Conversion de la confirmation de reservation
    public static ConfirmationReservation versDomaine(
            String idAgence,
            ReserverResponse response
    ) {

        return new ConfirmationReservation(
                response.getReferenceReservation(),
                new IdentifiantOffre(
                        idAgence,
                        response.getIdOffre()
                ),
                response.getIdHotel(),
                LocalDate.parse(
                        response.getSejour().getDateArrivee()
                ),
                LocalDate.parse(
                        response.getSejour().getDateDepart()
                ),
                response.getSejour().getNombrePersonnes(),
                response.getPrixTotalCentimes()
        );
    }
}