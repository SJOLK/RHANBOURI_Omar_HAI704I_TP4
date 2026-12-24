package hai704i.agence.service;

import hai704i.agence.configuration.AgenceProperties;
import hai704i.agence.domaine.*;
import hai704i.agence.grpc.PasserelleHotel;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.concurrent.CancellationException;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorCompletionService;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import java.util.function.BooleanSupplier;
import java.util.function.Consumer;
import java.util.concurrent.Executor;

@Service
public class GestionRecherche {

    private final AgenceProperties properties;
    private final PasserelleHotel passerelleHotel;
    private final ExecutorService executeurHotels;

    public GestionRecherche(
            AgenceProperties properties,
            PasserelleHotel passerelleHotel,
            ExecutorService executeurHotels
    ) {
        this.properties = properties;
        this.passerelleHotel = passerelleHotel;
        this.executeurHotels = executeurHotels;
    }

    // Recherche aupres d'un hotel partenaire
    private ResultatHotel rechercherHotel(
            String idHotel,
            RechercheHotel recherche
    ) {

        try {

            List<OffreAgence> offres =
                    passerelleHotel.rechercher(
                            idHotel,
                            recherche
                    );

            return ResultatHotel.succes(offres);

        } catch (ExceptionHotel e) {

            return ResultatHotel.echec(
                    e.getEchec()
            );
        }
    }

    // Transmission progressive des resultats des hotels
    public void rechercherEnFlux(
            RechercheHotel recherche,
            Consumer<ResultatHotel> destinataire,
            BooleanSupplier estAnnule,
            Executor executeur
    ) {

        ExecutorCompletionService<ResultatHotel> completion =
                new ExecutorCompletionService<>(executeur);

        List<Future<ResultatHotel>> appels =
                new ArrayList<>();

        try {

            // Lancement des recherches aupres des hotels
            for (AgenceProperties.HotelProperties hotel
                    : properties.hotels()) {

                if (estAnnule.getAsBoolean()) {
                    return;
                }

                Future<ResultatHotel> appel =
                        completion.submit(
                                () -> rechercherHotel(
                                        hotel.id(),
                                        recherche
                                )
                        );

                appels.add(appel);
            }

            int resultatsRecus = 0;

            // Transmission des resultats disponibles
            while (resultatsRecus < appels.size()) {

                if (estAnnule.getAsBoolean()) {
                    return;
                }

                Future<ResultatHotel> appel =
                        completion.poll(
                                50,
                                TimeUnit.MILLISECONDS
                        );

                if (appel == null) {
                    continue;
                }

                ResultatHotel resultat = appel.get();

                if (estAnnule.getAsBoolean()) {
                    return;
                }

                destinataire.accept(resultat);

                resultatsRecus++;
            }

        } catch (InterruptedException e) {

            Thread.currentThread().interrupt();

            throw new CancellationException(
                    "Recherche interrompue"
            );

        } catch (ExecutionException e) {

            throw new IllegalStateException(
                    "Erreur pendant la recherche",
                    e.getCause()
            );

        } finally {

            // Arret des recherches encore en cours
            for (Future<ResultatHotel> appel : appels) {

                if (!appel.isDone()) {
                    appel.cancel(true);
                }
            }
        }
    }

    // Recherche globale aupres des hotels partenaires
    public ResultatRecherche rechercher(
            RechercheHotel recherche
    ) {

        List<OffreAgence> offres = new ArrayList<>();
        List<EchecHotel> echecs = new ArrayList<>();

        rechercherEnFlux(
                recherche,
                resultat -> {
                    offres.addAll(resultat.offres());
                    echecs.addAll(resultat.echecs());
                },
                () -> false,
                executeurHotels
        );

        offres.sort(
                Comparator.comparingLong(
                        OffreAgence::prixTotalCentimes
                )
        );

        return new ResultatRecherche(
                offres,
                echecs
        );
    }
}
