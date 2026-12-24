package hai704i.hotel.serveur.grpc;

import hai704i.hotel.serveur.configuration.HotelProperties;
import io.grpc.Context;
import io.grpc.Status;
import io.grpc.StatusRuntimeException;
import org.springframework.stereotype.Component;

import java.util.concurrent.TimeUnit;

@Component
public class SimulationLatence {

    private final HotelProperties properties;

    public SimulationLatence(HotelProperties properties) {
        this.properties = properties;
    }

    // Simulation du retard de traitement de l'hotel
    public void appliquer() {

        long delaiMs = properties.delaiMs();

        long debut = System.nanoTime();

        long fin = debut
                + TimeUnit.MILLISECONDS.toNanos(delaiMs);

        System.out.println(
                "[Hotel " + properties.id()
                        + "] Debut du traitement"
                        + " - delai prevu : "
                        + delaiMs + " ms"
        );

        try {

            while (System.nanoTime() < fin) {

                verifierAnnulation();

                long restant = fin - System.nanoTime();

                if (restant > 0) {
                    TimeUnit.NANOSECONDS.sleep(
                            Math.min(
                                    restant,
                                    TimeUnit.MILLISECONDS.toNanos(50)
                            )
                    );
                }
            }

            verifierAnnulation();

            afficherDuree(
                    "Fin normale de la simulation",
                    debut
            );

        } catch (InterruptedException e) {

            Thread.currentThread().interrupt();

            afficherDuree(
                    "Traitement interrompu",
                    debut
            );

            throw Status.CANCELLED
                    .withDescription("Traitement interrompu")
                    .asRuntimeException();

        } catch (StatusRuntimeException e) {

            if (e.getStatus().getCode()
                    == Status.Code.CANCELLED) {

                afficherDuree(
                        "Traitement annule",
                        debut
                );
            }

            throw e;
        }
    }

    // Arret du traitement lorsque l'appel est annule
    private void verifierAnnulation() {

        if (Context.current().isCancelled()) {

            throw Status.CANCELLED
                    .withDescription("Appel annule")
                    .asRuntimeException();
        }
    }

    // Affichage de la duree du traitement
    private void afficherDuree(
            String evenement,
            long debut
    ) {

        long dureeMs = TimeUnit.NANOSECONDS.toMillis(
                System.nanoTime() - debut
        );

        System.out.println(
                "[Hotel " + properties.id()
                        + "] " + evenement
                        + " apres " + dureeMs + " ms"
        );
    }
}
