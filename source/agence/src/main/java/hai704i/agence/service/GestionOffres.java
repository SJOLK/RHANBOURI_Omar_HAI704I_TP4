package hai704i.agence.service;

import hai704i.agence.configuration.AgenceProperties;
import hai704i.agence.domaine.*;
import hai704i.agence.grpc.PasserelleHotel;
import org.springframework.stereotype.Service;

@Service
public class GestionOffres {

    private final AgenceProperties properties;
    private final PasserelleHotel passerelleHotel;

    public GestionOffres(
            AgenceProperties properties,
            PasserelleHotel passerelleHotel
    ) {
        this.properties = properties;
        this.passerelleHotel = passerelleHotel;
    }

    // Identification de l'hotel partenaire
    private IdentifiantOffre identifierOffre(
            String idOffre
    ) {

        IdentifiantOffre identifiant =
                IdentifiantOffre.analyser(idOffre);

        boolean hotelConnu = properties.hotels()
                .stream()
                .anyMatch(hotel ->
                        hotel.id().equals(
                                identifiant.idHotel()
                        )
                );

        if (!hotelConnu) {

            throw new ExceptionHotel(
                    new EchecHotel(
                            identifiant.idHotel(),
                            CauseEchec.OFFRE_INTROUVABLE,
                            "NOT_FOUND",
                            "Hotel partenaire inconnu : "
                                    + identifiant.idHotel()
                    )
            );
        }

        return identifiant;
    }

    // Consultation d'une offre partenaire
    public OffreAgence consulter(
            String idOffre
    ) {

        IdentifiantOffre identifiant =
                identifierOffre(idOffre);

        return passerelleHotel.consulter(
                identifiant
        );
    }

    // Recuperation de la photo d'une offre
    public PhotoAgence obtenirPhoto(
            String idOffre
    ) {

        IdentifiantOffre identifiant =
                identifierOffre(idOffre);

        return passerelleHotel.obtenirPhoto(
                identifiant
        );
    }

    // Reservation d'une offre partenaire
    public ReservationAgence reserver(
            DemandeReservation demande
    ) {

        IdentifiantOffre identifiant =
                identifierOffre(
                        demande.idOffre()
                );

        return passerelleHotel.reserver(
                identifiant,
                demande
        );
    }
}
