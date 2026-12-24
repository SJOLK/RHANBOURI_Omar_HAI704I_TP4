package hai704i.comparateur.grpc;

import hai704i.comparateur.configuration.ComparateurProperties;
import hai704i.agence.contrat.v1.*;

import org.springframework.stereotype.Component;

import java.util.Iterator;
import java.util.concurrent.TimeUnit;

@Component
public class ClientAgence {

    private final GestionCanaux gestionCanaux;
    private final ComparateurProperties properties;

    public ClientAgence(
            GestionCanaux gestionCanaux,
            ComparateurProperties properties
    ) {
        this.gestionCanaux = gestionCanaux;
        this.properties = properties;
    }

    private AgenceServiceGrpc.AgenceServiceBlockingStub creerStub(
            String idAgence
    ) {
        return AgenceServiceGrpc
                .newBlockingStub(
                        gestionCanaux.obtenirCanal(idAgence)
                )
                .withDeadlineAfter(
                        properties.deadlineMs(),
                        TimeUnit.MILLISECONDS
                );
    }

    public Iterator<EvenementRecherche> rechercherOffres(
            String idAgence,
            RechercherOffresRequest request
    ) {
        return creerStub(idAgence)
                .rechercherOffres(request);
    }

    public ConsulterOffreResponse consulterOffre(
            String idAgence,
            ConsulterOffreRequest request
    ) {
        return creerStub(idAgence)
                .consulterOffre(request);
    }

    public ObtenirPhotoResponse obtenirPhoto(
            String idAgence,
            ObtenirPhotoRequest request
    ) {
        return creerStub(idAgence)
                .obtenirPhoto(request);
    }

    public ReserverResponse reserver(
            String idAgence,
            ReserverRequest request
    ) {
        return creerStub(idAgence)
                .reserver(request);
    }
}