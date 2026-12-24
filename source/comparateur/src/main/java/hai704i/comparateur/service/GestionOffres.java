package hai704i.comparateur.service;

import hai704i.comparateur.configuration.ComparateurProperties;
import hai704i.comparateur.domaine.*;
import hai704i.comparateur.grpc.PasserelleAgence;

import org.springframework.stereotype.Service;

@Service
public class GestionOffres {

    private final ComparateurProperties properties;
    private final PasserelleAgence passerelleAgence;

    public GestionOffres(
            ComparateurProperties properties,
            PasserelleAgence passerelleAgence
    ) {
        this.properties = properties;
        this.passerelleAgence = passerelleAgence;
    }

    // Consultation des details d'une offre
    public OffreComparateur consulter(
            IdentifiantOffre identifiant
    ) {
        verifierIdentifiant(identifiant);

        return passerelleAgence.consulter(identifiant);
    }

    // Recuperation de la photo d'une chambre
    public PhotoChambre obtenirPhoto(
            IdentifiantOffre identifiant
    ) {
        verifierIdentifiant(identifiant);

        return passerelleAgence.obtenirPhoto(identifiant);
    }

    // Reservation de l'offre selectionnee
    public ConfirmationReservation reserver(
            DemandeReservation demande
    ) {

        if (demande == null) {
            throw new IllegalArgumentException(
                    "La demande de reservation est obligatoire"
            );
        }

        verifierIdentifiant(demande.identifiant());

        return passerelleAgence.reserver(demande);
    }

    // Verification de l'agence associee a l'offre
    private void verifierIdentifiant(
            IdentifiantOffre identifiant
    ) {

        if (identifiant == null) {
            throw new IllegalArgumentException(
                    "L'identifiant de l'offre est obligatoire"
            );
        }

        boolean agenceConnue = properties.agences()
                .stream()
                .anyMatch(agence ->
                        agence.id().equals(
                                identifiant.idAgence()
                        )
                );

        if (!agenceConnue) {
            throw new IllegalArgumentException(
                    "Agence inconnue : "
                            + identifiant.idAgence()
            );
        }
    }
}