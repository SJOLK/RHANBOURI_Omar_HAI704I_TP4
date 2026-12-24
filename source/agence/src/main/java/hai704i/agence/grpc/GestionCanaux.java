package hai704i.agence.grpc;

import hai704i.agence.configuration.AgenceProperties;
import io.grpc.ManagedChannel;
import io.grpc.ManagedChannelBuilder;
import jakarta.annotation.PostConstruct;
import jakarta.annotation.PreDestroy;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.TimeUnit;

@Component
public class GestionCanaux {

    private static final Logger LOGGER =
            LoggerFactory.getLogger(GestionCanaux.class);

    private final AgenceProperties properties;

    private final Map<String, ManagedChannel> canaux =
            new HashMap<>();

    public GestionCanaux(AgenceProperties properties) {
        this.properties = properties;
    }

    // Initialisation des canaux des hotels partenaires
    @PostConstruct
    public void initialiser() {

        for (AgenceProperties.HotelProperties hotel
                : properties.hotels()) {

            ManagedChannel canal = ManagedChannelBuilder
                    .forAddress(hotel.hote(), hotel.port())
                    .usePlaintext()
                    .build();

            canaux.put(hotel.id(), canal);

            LOGGER.info(
                    "Canal gRPC cree pour {} : {}:{}",
                    hotel.id(),
                    hotel.hote(),
                    hotel.port()
            );
        }
    }

    // Recuperation du canal d'un hotel partenaire
    public ManagedChannel obtenirCanal(String idHotel) {

        ManagedChannel canal = canaux.get(idHotel);

        if (canal == null) {
            throw new IllegalArgumentException(
                    "Hotel inconnu : " + idHotel
            );
        }

        return canal;
    }

    // Fermeture des canaux a l'arret de l'agence
    @PreDestroy
    public void fermer() {

        canaux.values().forEach(ManagedChannel::shutdown);

        canaux.forEach((idHotel, canal) -> {

            try {
                if (!canal.awaitTermination(
                        2, TimeUnit.SECONDS)) {
                    canal.shutdownNow();
                }

            } catch (InterruptedException e) {
                canal.shutdownNow();
                Thread.currentThread().interrupt();
            }

            LOGGER.info(
                    "Fermeture du canal gRPC de {}",
                    idHotel
            );
        });

        canaux.clear();
    }
}
