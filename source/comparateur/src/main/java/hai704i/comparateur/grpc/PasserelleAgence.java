package hai704i.comparateur.grpc;

import hai704i.agence.contrat.v1.EvenementRecherche;
import hai704i.agence.contrat.v1.RechercherOffresRequest;

import hai704i.comparateur.domaine.*;

import io.grpc.StatusRuntimeException;
import org.springframework.stereotype.Component;

import hai704i.agence.contrat.v1.ConsulterOffreResponse;
import hai704i.agence.contrat.v1.ObtenirPhotoResponse;
import hai704i.agence.contrat.v1.ReserverResponse;

import java.util.Iterator;
import java.util.function.Consumer;

@Component
public class PasserelleAgence {

    private final ClientAgence clientAgence;

    public PasserelleAgence(ClientAgence clientAgence) {
        this.clientAgence = clientAgence;
    }

    public void rechercher(
            String idAgence,
            RechercheSejour recherche,
            Consumer<OffreComparateur> receptionOffre,
            Consumer<EchecDistant> receptionEchec
    ) {

        RechercherOffresRequest request =
                AgenceMapper.versProto(recherche);

        try {

            Iterator<EvenementRecherche> evenements =
                    clientAgence.rechercherOffres(
                            idAgence,
                            request
                    );

            while (evenements.hasNext()) {

                EvenementRecherche evenement =
                        evenements.next();

                switch (evenement.getEvenementCase()) {

                    case OFFRE -> receptionOffre.accept(
                            AgenceMapper.versDomaine(
                                    idAgence,
                                    evenement.getOffre()
                            )
                    );

                    case ECHEC -> receptionEchec.accept(
                            AgenceMapper.versDomaine(
                                    idAgence,
                                    evenement.getEchec()
                            )
                    );

                    case EVENEMENT_NOT_SET ->
                            receptionEchec.accept(
                                    new EchecDistant(
                                            idAgence,
                                            null,
                                            CauseEchec.ERREUR_DISTANTE_INCONNUE,
                                            "Evenement de recherche vide"
                                    )
                            );
                }
            }

        } catch (StatusRuntimeException e) {

            receptionEchec.accept(
                    TraducteurStatuts
                            .traduire(idAgence, e)
                            .getEchec()
            );
        }
    }
    // Consultation d'une offre selectionnee
    public OffreComparateur consulter(
            IdentifiantOffre identifiant
    ) {

        try {

            ConsulterOffreResponse response =
                    clientAgence.consulterOffre(
                            identifiant.idAgence(),
                            AgenceMapper.versConsultationProto(
                                    identifiant
                            )
                    );

            return AgenceMapper.versDomaine(
                    identifiant.idAgence(),
                    response.getOffre()
            );

        } catch (StatusRuntimeException e) {

            throw TraducteurStatuts.traduire(
                    identifiant.idAgence(),
                    e
            );
        }
    }

    // Recuperation de la photo d'une chambre
    public PhotoChambre obtenirPhoto(
            IdentifiantOffre identifiant
    ) {

        try {

            ObtenirPhotoResponse response =
                    clientAgence.obtenirPhoto(
                            identifiant.idAgence(),
                            AgenceMapper.versPhotoProto(
                                    identifiant
                            )
                    );

            return AgenceMapper.versDomaine(response);

        } catch (StatusRuntimeException e) {

            throw TraducteurStatuts.traduire(
                    identifiant.idAgence(),
                    e
            );
        }
    }

    // Reservation aupres de l'agence selectionnee
    public ConfirmationReservation reserver(
            DemandeReservation demande
    ) {

        String idAgence =
                demande.identifiant().idAgence();

        try {

            ReserverResponse response =
                    clientAgence.reserver(
                            idAgence,
                            AgenceMapper.versProto(demande)
                    );

            return AgenceMapper.versDomaine(
                    idAgence,
                    response
            );

        } catch (StatusRuntimeException e) {

            throw TraducteurStatuts.traduire(
                    idAgence,
                    e
            );
        }
    }
}