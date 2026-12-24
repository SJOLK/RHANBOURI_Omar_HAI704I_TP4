package hai704i.comparateur.service;

import hai704i.comparateur.configuration.ComparateurProperties;
import hai704i.comparateur.domaine.*;
import hai704i.comparateur.grpc.PasserelleAgence;

import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutorService;
import java.util.function.Consumer;

@Service
public class GestionRecherche {

    private final ComparateurProperties properties;
    private final PasserelleAgence passerelleAgence;
    private final ClassementOffres classementOffres;
    private final ExecutorService executeurAgences;

    public GestionRecherche(
            ComparateurProperties properties,
            PasserelleAgence passerelleAgence,
            ClassementOffres classementOffres,
            ExecutorService executeurAgences
    ) {
        this.properties = properties;
        this.passerelleAgence = passerelleAgence;
        this.classementOffres = classementOffres;
        this.executeurAgences = executeurAgences;
    }

    public ResultatRecherche rechercher(
            RechercheSejour recherche,
            Consumer<OffreComparateur> receptionOffre,
            Consumer<EchecDistant> receptionEchec
    ) {

        List<OffreComparateur> offres = new ArrayList<>();
        List<EchecDistant> echecs = new ArrayList<>();

        Object verrou = new Object();

        // Reception progressive des offres
        Consumer<OffreComparateur> traiterOffre = offre -> {

            synchronized (verrou) {
                offres.add(offre);
                receptionOffre.accept(offre);
            }
        };

        // Reception progressive des echecs
        Consumer<EchecDistant> traiterEchec = echec -> {

            synchronized (verrou) {
                echecs.add(echec);
                receptionEchec.accept(echec);
            }
        };

        // Recherche simultanee aupres des agences
        List<CompletableFuture<Void>> taches =
                properties.agences()
                        .stream()
                        .map(agence ->
                                CompletableFuture.runAsync(
                                        () -> passerelleAgence.rechercher(
                                                agence.id(),
                                                recherche,
                                                traiterOffre,
                                                traiterEchec
                                        ),
                                        executeurAgences
                                )
                        )
                        .toList();

        // Attente de la fin des recherches
        CompletableFuture.allOf(
                taches.toArray(CompletableFuture[]::new)
        ).join();

        // Classement final des offres
        return new ResultatRecherche(
                classementOffres.classer(offres),
                echecs
        );
    }
}