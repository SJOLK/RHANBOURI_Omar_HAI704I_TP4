package hai704i.agence.grpc;

import hai704i.agence.configuration.AgenceProperties;
import hai704i.agence.contrat.v1.*;
import hai704i.agence.domaine.OffreAgence;
import hai704i.agence.domaine.RechercheHotel;
import hai704i.agence.service.GestionRecherche;

import io.grpc.Context;
import io.grpc.Status;
import io.grpc.stub.StreamObserver;

import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.concurrent.CancellationException;

import com.google.protobuf.ByteString;
import hai704i.agence.domaine.DemandeReservation;
import hai704i.agence.domaine.ExceptionHotel;
import hai704i.agence.domaine.PhotoAgence;
import hai704i.agence.domaine.ReservationAgence;
import hai704i.agence.service.GestionOffres;
import java.util.function.Supplier;

import java.util.concurrent.ExecutorService;

@Service
public class ServiceAgence
        extends AgenceServiceGrpc.AgenceServiceImplBase {

    private final GestionRecherche gestionRecherche;
    private final AgenceProperties properties;
    private final ExecutorService executeurHotels;
    private final GestionOffres gestionOffres;

    public ServiceAgence(
            GestionRecherche gestionRecherche,
            AgenceProperties properties,
            ExecutorService executeurHotels,
            GestionOffres gestionOffres
    ) {
        this.gestionRecherche = gestionRecherche;
        this.properties = properties;
        this.executeurHotels = executeurHotels;
        this.gestionOffres = gestionOffres;
    }

    // Recherche et transmission progressive des offres
    @Override
    public void rechercherOffres(
            RechercherOffresRequest request,
            StreamObserver<EvenementRecherche> responseObserver
    ) {

        Context contexte = Context.current();

        try {

            if (!request.hasSejour()) {
                throw new IllegalArgumentException(
                        "Le sejour est obligatoire"
                );
            }

            Sejour sejour = request.getSejour();

            RechercheHotel recherche = new RechercheHotel(
                    LocalDate.parse(sejour.getDateArrivee()),
                    LocalDate.parse(sejour.getDateDepart()),
                    sejour.getNombrePersonnes(),
                    request.hasPrixMaxCentimes()
                            ? request.getPrixMaxCentimes()
                            : null
            );

            gestionRecherche.rechercherEnFlux(

                    recherche,

                    resultat -> {

                        // Transmission des offres disponibles
                        for (OffreAgence offre
                                : resultat.offres()) {

                            if (contexte.isCancelled()) {
                                return;
                            }

                            EvenementRecherche evenement =
                                    EvenementRecherche.newBuilder()
                                            .setOffre(
                                                    AgenceMapper.versProto(
                                                            properties.id(),
                                                            offre
                                                    )
                                            )
                                            .build();

                            responseObserver.onNext(evenement);
                        }

                        // Transmission des echecs des hotels
                        for (hai704i.agence.domaine.EchecHotel echec
                                : resultat.echecs()) {

                            if (contexte.isCancelled()) {
                                return;
                            }

                            EvenementRecherche evenement =
                                    EvenementRecherche.newBuilder()
                                            .setEchec(
                                                    AgenceMapper.versProto(
                                                            echec
                                                    )
                                            )
                                            .build();

                            responseObserver.onNext(evenement);
                        }
                    },

                    contexte::isCancelled,

                    contexte.fixedContextExecutor(executeurHotels)
            );

            if (!contexte.isCancelled()) {

                responseObserver.onCompleted();

            } else {

                System.out.println(
                        "[Agence " + properties.id()
                                + "] Recherche annulee par le client"
                                + " ou deadline depassee"
                );
            }

        } catch (DateTimeParseException e) {

            if (!contexte.isCancelled()) {
                responseObserver.onError(
                        Status.INVALID_ARGUMENT
                                .withDescription(
                                        "Format de date attendu : AAAA-MM-JJ"
                                )
                                .asRuntimeException()
                );
            }

        } catch (IllegalArgumentException e) {

            if (!contexte.isCancelled()) {
                responseObserver.onError(
                        Status.INVALID_ARGUMENT
                                .withDescription(e.getMessage())
                                .asRuntimeException()
                );
            }

        } catch (CancellationException e) {

            if (!contexte.isCancelled()) {
                responseObserver.onError(
                        Status.CANCELLED
                                .withDescription(
                                        "Recherche interrompue"
                                )
                                .asRuntimeException()
                );
            }

        } catch (RuntimeException e) {

            if (!contexte.isCancelled()) {
                responseObserver.onError(
                        Status.INTERNAL
                                .withDescription(
                                        "Erreur interne de l'agence"
                                )
                                .asRuntimeException()
                );
            }
        }
    }

    // Traitement d'une demande avec transmission du resultat
    private <T> void executerUnaire(
            Supplier<T> traitement,
            StreamObserver<T> responseObserver
    ) {

        Context contexte = Context.current();

        try {

            if (contexte.isCancelled()) {
                return;
            }

            T resultat = traitement.get();

            if (!contexte.isCancelled()) {

                responseObserver.onNext(resultat);
                responseObserver.onCompleted();
            }

        } catch (ExceptionHotel e) {

            if (!contexte.isCancelled()) {

                responseObserver.onError(
                        TraducteurStatuts.versGrpc(e)
                );
            }

        } catch (DateTimeParseException e) {

            if (!contexte.isCancelled()) {

                responseObserver.onError(
                        Status.INVALID_ARGUMENT
                                .withDescription(
                                        "Format de date attendu : AAAA-MM-JJ"
                                )
                                .asRuntimeException()
                );
            }

        } catch (IllegalArgumentException e) {

            if (!contexte.isCancelled()) {

                responseObserver.onError(
                        Status.INVALID_ARGUMENT
                                .withDescription(e.getMessage())
                                .asRuntimeException()
                );
            }

        } catch (RuntimeException e) {

            if (!contexte.isCancelled()) {

                responseObserver.onError(
                        Status.INTERNAL
                                .withDescription(
                                        "Erreur interne de l'agence"
                                )
                                .asRuntimeException()
                );
            }
        }
    }


    // Consultation d'une offre partenaire
    @Override
    public void consulterOffre(
            ConsulterOffreRequest request,
            StreamObserver<ConsulterOffreResponse> responseObserver
    ) {

        executerUnaire(() -> {

            OffreAgence offre =
                    gestionOffres.consulter(
                            request.getIdOffre()
                    );

            return ConsulterOffreResponse.newBuilder()
                    .setOffre(
                            AgenceMapper.versProto(
                                    properties.id(),
                                    offre
                            )
                    )
                    .build();

        }, responseObserver);
    }


    // Transmission de la photo d'une chambre
    @Override
    public void obtenirPhoto(
            ObtenirPhotoRequest request,
            StreamObserver<ObtenirPhotoResponse> responseObserver
    ) {

        executerUnaire(() -> {

            PhotoAgence photo =
                    gestionOffres.obtenirPhoto(
                            request.getIdOffre()
                    );

            return ObtenirPhotoResponse.newBuilder()
                    .setContenu(
                            ByteString.copyFrom(
                                    photo.contenu()
                            )
                    )
                    .setTypeMedia(
                            photo.typeMedia()
                    )
                    .build();

        }, responseObserver);
    }


    // Transmission d'une demande de reservation
    @Override
    public void reserver(
            ReserverRequest request,
            StreamObserver<ReserverResponse> responseObserver
    ) {

        executerUnaire(() -> {

            if (!request.hasSejour()) {

                throw new IllegalArgumentException(
                        "Le sejour est obligatoire"
                );
            }

            Sejour sejour = request.getSejour();

            RechercheHotel recherche = new RechercheHotel(
                    LocalDate.parse(sejour.getDateArrivee()),
                    LocalDate.parse(sejour.getDateDepart()),
                    sejour.getNombrePersonnes(),
                    null
            );

            DemandeReservation demande =
                    new DemandeReservation(
                            request.getIdOffre(),
                            recherche,
                            request.getNomClient(),
                            request.getPrenomClient(),
                            request.getCleIdempotence()
                    );

            ReservationAgence reservation =
                    gestionOffres.reserver(demande);

            Sejour sejourReserve = Sejour.newBuilder()
                    .setDateArrivee(
                            reservation.dateArrivee()
                    )
                    .setDateDepart(
                            reservation.dateDepart()
                    )
                    .setNombrePersonnes(
                            reservation.nombrePersonnes()
                    )
                    .build();

            return ReserverResponse.newBuilder()
                    .setReferenceReservation(
                            reservation.referenceReservation()
                    )
                    .setIdOffre(
                            reservation.idOffre()
                    )
                    .setIdAgence(
                            properties.id()
                    )
                    .setIdHotel(
                            reservation.idHotel()
                    )
                    .setSejour(sejourReserve)
                    .setPrixTotalCentimes(
                            reservation.prixTotalCentimes()
                    )
                    .build();

        }, responseObserver);
    }

}
