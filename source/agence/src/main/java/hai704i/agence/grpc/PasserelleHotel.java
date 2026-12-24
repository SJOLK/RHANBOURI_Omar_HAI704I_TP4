package hai704i.agence.grpc;

import hai704i.agence.domaine.*;
import hai704i.hotel.contrat.v1.*;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class PasserelleHotel {

    private final ClientHotel clientHotel;

    public PasserelleHotel(ClientHotel clientHotel) {
        this.clientHotel = clientHotel;
    }

    // Preparation du sejour
    private Sejour construireSejour(
            RechercheHotel recherche
    ) {

        return Sejour.newBuilder()
                .setDateArrivee(
                        recherche.dateArrivee().toString()
                )
                .setDateDepart(
                        recherche.dateDepart().toString()
                )
                .setNombrePersonnes(
                        recherche.nombrePersonnes()
                )
                .build();
    }

    // Recherche des offres d'un hotel partenaire
    public List<OffreAgence> rechercher(
            String idHotel,
            RechercheHotel recherche
    ) {

        RechercherOffresRequest.Builder request =
                RechercherOffresRequest.newBuilder()
                        .setSejour(
                                construireSejour(recherche)
                        );

        if (recherche.prixMaxCentimes() != null) {

            request.setPrixMaxCentimes(
                    recherche.prixMaxCentimes()
            );
        }

        RechercherOffresResponse response =
                clientHotel.rechercherOffres(
                        idHotel,
                        request.build()
                );

        return response.getOffresList()
                .stream()
                .map(offre ->
                        OffreMapper.versDomaine(idHotel, offre)
                )
                .toList();
    }

    // Consultation d'une offre
    public OffreAgence consulter(
            IdentifiantOffre identifiant
    ) {

        ConsulterOffreRequest request =
                ConsulterOffreRequest.newBuilder()
                        .setIdOffre(
                                identifiant.idOffreLocale()
                        )
                        .build();

        ConsulterOffreResponse response =
                clientHotel.consulterOffre(
                        identifiant.idHotel(),
                        request
                );

        return OffreMapper.versDomaine(
                identifiant.idHotel(),
                response.getOffre()
        );
    }

    // Recuperation de la photo d'une chambre
    public PhotoAgence obtenirPhoto(
            IdentifiantOffre identifiant
    ) {

        ObtenirPhotoRequest request =
                ObtenirPhotoRequest.newBuilder()
                        .setIdOffre(
                                identifiant.idOffreLocale()
                        )
                        .build();

        ObtenirPhotoResponse response =
                clientHotel.obtenirPhoto(
                        identifiant.idHotel(),
                        request
                );

        return new PhotoAgence(
                response.getContenu().toByteArray(),
                response.getTypeMedia()
        );
    }

    // Transmission d'une reservation a l'hotel
    public ReservationAgence reserver(
            IdentifiantOffre identifiant,
            DemandeReservation demande
    ) {

        ReserverRequest request =
                ReserverRequest.newBuilder()
                        .setIdOffre(
                                identifiant.idOffreLocale()
                        )
                        .setSejour(
                                construireSejour(demande.sejour())
                        )
                        .setNomClient(
                                demande.nomClient()
                        )
                        .setPrenomClient(
                                demande.prenomClient()
                        )
                        .setCleIdempotence(
                                demande.cleIdempotence()
                        )
                        .build();

        ReserverResponse response =
                clientHotel.reserver(
                        identifiant.idHotel(),
                        request
                );

        Sejour sejour = response.getSejour();

        return new ReservationAgence(
                response.getReferenceReservation(),
                identifiant.idHotel() + ":"
                        + response.getIdOffre(),
                identifiant.idHotel(),
                sejour.getDateArrivee(),
                sejour.getDateDepart(),
                sejour.getNombrePersonnes(),
                response.getPrixTotalCentimes()
        );
    }
}
