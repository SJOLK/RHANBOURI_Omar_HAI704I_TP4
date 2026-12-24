package hai704i.agence.grpc;

import hai704i.agence.configuration.AgenceProperties;
import hai704i.hotel.contrat.v1.*;
import io.grpc.Metadata;
import io.grpc.stub.MetadataUtils;
import org.springframework.stereotype.Component;

import io.grpc.StatusRuntimeException;
import java.util.function.Supplier;

import java.util.concurrent.TimeUnit;

@Component
public class ClientHotel {

    private static final Metadata.Key<String> ID_AGENCE =
            Metadata.Key.of(
                    "x-agency-id",
                    Metadata.ASCII_STRING_MARSHALLER
            );

    private static final Metadata.Key<String> SECRET_AGENCE =
            Metadata.Key.of(
                    "x-agency-secret",
                    Metadata.ASCII_STRING_MARSHALLER
            );

    private final GestionCanaux gestionCanaux;
    private final AgenceProperties properties;

    public ClientHotel(
            GestionCanaux gestionCanaux,
            AgenceProperties properties
    ) {
        this.gestionCanaux = gestionCanaux;
        this.properties = properties;
    }

    // Preparation d'un appel authentifie vers un hotel
    private HotelServiceGrpc.HotelServiceBlockingStub creerStub(
            String idHotel
    ) {

        AgenceProperties.HotelProperties hotel =
                properties.hotels()
                        .stream()
                        .filter(h -> h.id().equals(idHotel))
                        .findFirst()
                        .orElseThrow(() ->
                                new IllegalArgumentException(
                                        "Hotel inconnu : " + idHotel
                                )
                        );

        Metadata metadata = new Metadata();

        metadata.put(ID_AGENCE, properties.id());
        metadata.put(SECRET_AGENCE, hotel.secret());

        return HotelServiceGrpc
                .newBlockingStub(
                        gestionCanaux.obtenirCanal(idHotel)
                )
                .withInterceptors(
                        MetadataUtils.newAttachHeadersInterceptor(
                                metadata
                        )
                )
                .withDeadlineAfter(
                        properties.deadlineMs(),
                        TimeUnit.MILLISECONDS
                );
    }


    // Execution d'un appel distant avec traduction des echecs
    private <T> T executer(
            String idHotel,
            Supplier<T> appel
    ) {
        try {
            return appel.get();

        } catch (StatusRuntimeException e) {
            throw TraducteurStatuts.traduire(idHotel, e);
        }
    }

    // Recherche des offres disponibles
    public RechercherOffresResponse rechercherOffres(
            String idHotel,
            RechercherOffresRequest request
    ) {
        return executer(idHotel, () ->
                creerStub(idHotel).rechercherOffres(request)
        );
    }

    // Consultation d'une offre
    public ConsulterOffreResponse consulterOffre(
            String idHotel,
            ConsulterOffreRequest request
    ) {
        return executer(idHotel, () ->
                creerStub(idHotel).consulterOffre(request)
        );
    }

    // Recuperation de la photo d'une chambre
    public ObtenirPhotoResponse obtenirPhoto(
            String idHotel,
            ObtenirPhotoRequest request
    ) {
        return executer(idHotel, () ->
                creerStub(idHotel).obtenirPhoto(request)
        );
    }

    // Transmission d'une demande de reservation
    public ReserverResponse reserver(
            String idHotel,
            ReserverRequest request
    ) {
        return executer(idHotel, () ->
                creerStub(idHotel).reserver(request)
        );
    }
}
