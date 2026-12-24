package hai704i.comparateur.grpc;

import hai704i.comparateur.configuration.ComparateurProperties;
import io.grpc.ManagedChannel;
import io.grpc.ManagedChannelBuilder;
import jakarta.annotation.PostConstruct;
import jakarta.annotation.PreDestroy;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.TimeUnit;

@Component
public class GestionCanaux {

    private final ComparateurProperties properties;

    private final Map<String, ManagedChannel> canaux =
            new HashMap<>();

    public GestionCanaux(ComparateurProperties properties) {
        this.properties = properties;
    }

    @PostConstruct
    public void initialiser() {

        for (ComparateurProperties.AgenceProperties agence
                : properties.agences()) {

            ManagedChannel canal = ManagedChannelBuilder
                    .forAddress(agence.hote(), agence.port())
                    .usePlaintext()
                    .build();

            canaux.put(agence.id(), canal);

            System.out.println(
                    "[Comparateur] Canal cree pour "
                            + agence.id()
                            + " : "
                            + agence.hote()
                            + ":"
                            + agence.port()
            );
        }
    }

    public ManagedChannel obtenirCanal(String idAgence) {

        ManagedChannel canal = canaux.get(idAgence);

        if (canal == null) {
            throw new IllegalArgumentException(
                    "Agence inconnue : " + idAgence
            );
        }

        return canal;
    }

    @PreDestroy
    public void fermer() {

        for (Map.Entry<String, ManagedChannel> entree
                : canaux.entrySet()) {

            ManagedChannel canal = entree.getValue();

            canal.shutdown();

            try {
                if (!canal.awaitTermination(2, TimeUnit.SECONDS)) {
                    canal.shutdownNow();
                }
            } catch (InterruptedException e) {
                canal.shutdownNow();
                Thread.currentThread().interrupt();
            }

            System.out.println(
                    "[Comparateur] Canal ferme pour "
                            + entree.getKey()
            );
        }

        canaux.clear();
    }
}