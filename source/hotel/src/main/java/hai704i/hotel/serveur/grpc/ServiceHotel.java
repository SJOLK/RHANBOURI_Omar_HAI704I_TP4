package hai704i.hotel.serveur.grpc;

import com.google.protobuf.ByteString;

import hai704i.hotel.contrat.v1.HotelServiceGrpc;
import hai704i.hotel.contrat.v1.RechercherOffresRequest;
import hai704i.hotel.contrat.v1.RechercherOffresResponse;
import hai704i.hotel.contrat.v1.ConsulterOffreRequest;
import hai704i.hotel.contrat.v1.ConsulterOffreResponse;
import hai704i.hotel.contrat.v1.ObtenirPhotoRequest;
import hai704i.hotel.contrat.v1.ObtenirPhotoResponse;
import hai704i.hotel.contrat.v1.ReserverRequest;
import hai704i.hotel.contrat.v1.ReserverResponse;

import hai704i.hotel.serveur.domaine.AgencePartenaire;
import hai704i.hotel.serveur.domaine.Offre;
import hai704i.hotel.serveur.domaine.Sejour;

import hai704i.hotel.serveur.persistence.Reservation;

import hai704i.hotel.serveur.service.GestionAgences;
import hai704i.hotel.serveur.service.GestionOffres;
import hai704i.hotel.serveur.service.GestionPhotos;
import hai704i.hotel.serveur.service.GestionReservations;

import io.grpc.Status;
import io.grpc.StatusRuntimeException;
import io.grpc.stub.StreamObserver;

import org.springframework.stereotype.Service;

import java.io.IOException;
import java.nio.file.NoSuchFileException;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.Optional;

@Service
public class ServiceHotel
        extends HotelServiceGrpc.HotelServiceImplBase {

    private final GestionOffres gestionOffres;
    private final GestionPhotos gestionPhotos;
    private final GestionAgences gestionAgences;
    private final GestionReservations gestionReservations;
    private final SimulationLatence simulationLatence;


    public ServiceHotel(
            GestionOffres gestionOffres,
            GestionPhotos gestionPhotos,
            GestionAgences gestionAgences,
            GestionReservations gestionReservations,
            SimulationLatence simulationLatence
    ) {
        this.gestionOffres = gestionOffres;
        this.gestionPhotos = gestionPhotos;
        this.gestionAgences = gestionAgences;
        this.gestionReservations = gestionReservations;
        this.simulationLatence = simulationLatence;
    }


    // Authentification de l'agence appelante
    private AgencePartenaire authentifierAgence() {

        return gestionAgences.authentifier(
                MetadonneesAgenceInterceptor.ID_AGENCE.get(),
                MetadonneesAgenceInterceptor.SECRET_AGENCE.get()
        );
    }

    @Override
    public void rechercherOffres(
            RechercherOffresRequest request,
            StreamObserver<RechercherOffresResponse> responseObserver
    ) {

        RechercherOffresResponse response;

        try {

            AgencePartenaire agence = authentifierAgence();
            simulationLatence.appliquer();

            if (!request.hasSejour()) {
                throw new IllegalArgumentException(
                        "Le sejour est obligatoire"
                );
            }

            Sejour sejour = HotelMapper.versDomaine(
                    request.getSejour()
            );

            Long prixMax = request.hasPrixMaxCentimes()
                    ? request.getPrixMaxCentimes()
                    : null;

            List<Offre> offres = gestionOffres.rechercher(
                    sejour,
                    prixMax,
                    agence
            );

            response = RechercherOffresResponse.newBuilder()
                    .addAllOffres(
                            offres.stream()
                                    .map(HotelMapper::versProto)
                                    .toList()
                    )
                    .build();

        } catch (StatusRuntimeException e) {

            responseObserver.onError(e);
            return;

        } catch (DateTimeParseException e) {

            responseObserver.onError(
                    Status.INVALID_ARGUMENT
                            .withDescription(
                                    "Format de date attendu : AAAA-MM-JJ"
                            )
                            .asRuntimeException()
            );
            return;

        } catch (IllegalArgumentException e) {

            responseObserver.onError(
                    Status.INVALID_ARGUMENT
                            .withDescription(e.getMessage())
                            .asRuntimeException()
            );
            return;

        } catch (RuntimeException e) {

            responseObserver.onError(
                    Status.INTERNAL
                            .withDescription("Erreur interne de l'hotel")
                            .asRuntimeException()
            );
            return;
        }

        responseObserver.onNext(response);
        responseObserver.onCompleted();
    }

    @Override
    public void consulterOffre(
            ConsulterOffreRequest request,
            StreamObserver<ConsulterOffreResponse> responseObserver
    ) {

        ConsulterOffreResponse response;

        try {

            AgencePartenaire agence = authentifierAgence();

            Optional<Offre> resultat = gestionOffres.consulter(
                    request.getIdOffre(),
                    agence
            );

            if (resultat.isEmpty()) {

                responseObserver.onError(
                        Status.NOT_FOUND
                                .withDescription("Offre introuvable")
                                .asRuntimeException()
                );
                return;
            }

            response = ConsulterOffreResponse.newBuilder()
                    .setOffre(HotelMapper.versProto(resultat.get()))
                    .build();

        } catch (StatusRuntimeException e) {

            responseObserver.onError(e);
            return;

        } catch (IllegalArgumentException e) {

            responseObserver.onError(
                    Status.INVALID_ARGUMENT
                            .withDescription(e.getMessage())
                            .asRuntimeException()
            );
            return;

        } catch (RuntimeException e) {

            responseObserver.onError(
                    Status.INTERNAL
                            .withDescription("Erreur interne de l'hotel")
                            .asRuntimeException()
            );
            return;
        }

        responseObserver.onNext(response);
        responseObserver.onCompleted();
    }

    @Override
    public void obtenirPhoto(
            ObtenirPhotoRequest request,
            StreamObserver<ObtenirPhotoResponse> responseObserver
    ) {

        ObtenirPhotoResponse response;

        try {

            AgencePartenaire agence = authentifierAgence();

            // Recherche de l'offre demandee
            Optional<Offre> resultat = gestionOffres.consulter(
                    request.getIdOffre(),
                    agence
            );

            if (resultat.isEmpty()) {

                responseObserver.onError(
                        Status.NOT_FOUND
                                .withDescription("Offre introuvable")
                                .asRuntimeException()
                );
                return;
            }

            Offre offre = resultat.get();

            // Recuperation de la photo de la chambre
            GestionPhotos.Photo photo = gestionPhotos.obtenirPhoto(
                    offre.chambre().photo()
            );

            // Construction de la reponse contenant l'image
            response = ObtenirPhotoResponse.newBuilder()
                    .setContenu(ByteString.copyFrom(photo.contenu()))
                    .setTypeMedia(photo.typeMedia())
                    .build();

        } catch (StatusRuntimeException e) {

            responseObserver.onError(e);
            return;

        } catch (NoSuchFileException e) {

            responseObserver.onError(
                    Status.NOT_FOUND
                            .withDescription("Photo introuvable")
                            .asRuntimeException()
            );
            return;

        } catch (IllegalArgumentException e) {

            responseObserver.onError(
                    Status.INVALID_ARGUMENT
                            .withDescription(e.getMessage())
                            .asRuntimeException()
            );
            return;

        } catch (IOException e) {

            responseObserver.onError(
                    Status.INTERNAL
                            .withDescription("Erreur de lecture de la photo")
                            .asRuntimeException()
            );
            return;

        } catch (RuntimeException e) {

            responseObserver.onError(
                    Status.INTERNAL
                            .withDescription("Erreur interne de l'hotel")
                            .asRuntimeException()
            );
            return;
        }

        responseObserver.onNext(response);
        responseObserver.onCompleted();
    }

    @Override
    public void reserver(
            ReserverRequest request,
            StreamObserver<ReserverResponse> responseObserver
    ) {

        ReserverResponse response;

        try {

            // Authentification et autorisation de l'agence
            AgencePartenaire agence = authentifierAgence();

            gestionAgences.verifierDroitReservation(agence);

            // Validation du sejour demande
            if (!request.hasSejour()) {
                throw new IllegalArgumentException(
                        "Le sejour est obligatoire"
                );
            }

            Sejour sejour = HotelMapper.versDomaine(
                    request.getSejour()
            );

            // Traitement de la reservation
            Reservation reservation = gestionReservations.reserver(
                    agence,
                    request.getIdOffre(),
                    sejour,
                    request.getNomClient(),
                    request.getPrenomClient(),
                    request.getCleIdempotence()
            );

            // Construction de la confirmation de reservation
            response = ReserverResponse.newBuilder()
                    .setReferenceReservation(reservation.getReference())
                    .setIdOffre(reservation.getIdOffre())
                    .setSejour(
                            hai704i.hotel.contrat.v1.Sejour.newBuilder()
                                    .setDateArrivee(
                                            reservation.getDateArrivee().toString()
                                    )
                                    .setDateDepart(
                                            reservation.getDateDepart().toString()
                                    )
                                    .setNombrePersonnes(
                                            reservation.getNombrePersonnes()
                                    )
                                    .build()
                    )
                    .setPrixTotalCentimes(
                            reservation.getPrixTotalCentimes()
                    )
                    .build();

        } catch (StatusRuntimeException e) {

            responseObserver.onError(e);
            return;

        } catch (DateTimeParseException e) {

            responseObserver.onError(
                    Status.INVALID_ARGUMENT
                            .withDescription(
                                    "Format de date attendu : AAAA-MM-JJ"
                            )
                            .asRuntimeException()
            );
            return;

        } catch (IllegalArgumentException e) {

            responseObserver.onError(
                    Status.INVALID_ARGUMENT
                            .withDescription(e.getMessage())
                            .asRuntimeException()
            );
            return;

        } catch (RuntimeException e) {

            responseObserver.onError(
                    Status.INTERNAL
                            .withDescription("Erreur interne de l'hotel")
                            .asRuntimeException()
            );
            return;
        }

        responseObserver.onNext(response);
        responseObserver.onCompleted();
    }
}