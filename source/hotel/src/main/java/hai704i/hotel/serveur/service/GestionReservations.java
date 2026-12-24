package hai704i.hotel.serveur.service;

import hai704i.hotel.serveur.domaine.AgencePartenaire;
import hai704i.hotel.serveur.domaine.Offre;
import hai704i.hotel.serveur.domaine.Sejour;

import hai704i.hotel.serveur.persistence.Reservation;
import hai704i.hotel.serveur.persistence.ReservationRepository;

import io.grpc.Status;

import org.springframework.stereotype.Service;

import java.util.Optional;
import java.util.UUID;

@Service
public class GestionReservations {

    private final ReservationRepository reservationRepository;
    private final GestionOffres gestionOffres;

    public GestionReservations(
            ReservationRepository reservationRepository,
            GestionOffres gestionOffres
    ) {
        this.reservationRepository = reservationRepository;
        this.gestionOffres = gestionOffres;
    }

    public synchronized Reservation reserver(
            AgencePartenaire agence,
            String idOffre,
            Sejour sejour,
            String nomClient,
            String prenomClient,
            String cleIdempotence
    ) {

        // Validation des informations de reservation
        verifierChamp(idOffre, "L'identifiant de l'offre");
        verifierChamp(nomClient, "Le nom du client");
        verifierChamp(prenomClient, "Le prenom du client");
        verifierChamp(cleIdempotence, "La cle d'idempotence");

        if (sejour == null) {
            throw Status.INVALID_ARGUMENT
                    .withDescription("Le sejour est obligatoire")
                    .asRuntimeException();
        }

        // Recherche d'une reservation deja effectuee
        Optional<Reservation> existante =
                reservationRepository.findByIdAgenceAndCleIdempotence(
                        agence.id(),
                        cleIdempotence
                );

        if (existante.isPresent()) {

            Reservation reservation = existante.get();

            if (!reservation.getIdOffre().equals(idOffre)
                    || !reservation.getDateArrivee().equals(sejour.arrivee())
                    || !reservation.getDateDepart().equals(sejour.depart())
                    || reservation.getNombrePersonnes() != sejour.nombrePersonnes()
                    || !reservation.getNomClient().equals(nomClient)
                    || !reservation.getPrenomClient().equals(prenomClient)) {

                throw Status.ALREADY_EXISTS
                        .withDescription(
                                "Cle d'idempotence deja utilisee pour une autre demande"
                        )
                        .asRuntimeException();
            }

            return reservation;
        }

        // Recherche de l'offre au tarif partenaire
        Offre offre = gestionOffres.consulter(idOffre, agence)
                .orElseThrow(() -> Status.NOT_FOUND
                        .withDescription("Offre introuvable")
                        .asRuntimeException());

        // Verification de la coherence du sejour
        if (!offre.sejour().equals(sejour)) {

            throw Status.INVALID_ARGUMENT
                    .withDescription(
                            "Le sejour ne correspond pas a l'offre"
                    )
                    .asRuntimeException();
        }

        // Verification de la disponibilite de la chambre
        boolean occupee = reservationRepository
                .existsByIdChambreAndDateArriveeLessThanAndDateDepartGreaterThan(
                        offre.chambre().id(),
                        sejour.depart(),
                        sejour.arrivee()
                );

        if (occupee) {

            throw Status.FAILED_PRECONDITION
                    .withDescription(
                            "Chambre deja reservee pour cette periode"
                    )
                    .asRuntimeException();
        }

        // Creation de la reservation
        Reservation reservation = new Reservation(
                UUID.randomUUID().toString(),
                agence.id(),
                idOffre,
                offre.chambre().id(),
                sejour.arrivee(),
                sejour.depart(),
                sejour.nombrePersonnes(),
                nomClient,
                prenomClient,
                offre.prixTotalCentimes(),
                cleIdempotence
        );

        // Enregistrement de la reservation
        return reservationRepository.saveAndFlush(reservation);
    }

    private void verifierChamp(String valeur, String nomChamp) {

        if (valeur == null || valeur.isBlank()) {

            throw Status.INVALID_ARGUMENT
                    .withDescription(nomChamp + " est obligatoire")
                    .asRuntimeException();
        }

        if (valeur.length() > 255) {

            throw Status.INVALID_ARGUMENT
                    .withDescription(nomChamp + " est trop long")
                    .asRuntimeException();
        }
    }
}