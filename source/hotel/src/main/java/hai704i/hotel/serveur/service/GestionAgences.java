package hai704i.hotel.serveur.service;

import hai704i.hotel.serveur.domaine.AgencePartenaire;

import io.grpc.Status;

import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class GestionAgences {

    private final List<AgencePartenaire> agences;

    public GestionAgences(
            @Qualifier("agencesPartenaires")
            List<AgencePartenaire> agences) {
        this.agences = agences;
    }

    public AgencePartenaire authentifier(String id, String secret) {

        if (id == null || id.isBlank()
                || secret == null || secret.isBlank()) {

            throw Status.UNAUTHENTICATED
                    .withDescription("Identifiant ou secret manquant")
                    .asRuntimeException();
        }

        return agences.stream()
                .filter(a -> a.id().equals(id))
                .filter(a -> a.secret().equals(secret))
                .findFirst()
                .orElseThrow(() -> Status.UNAUTHENTICATED
                        .withDescription("Identifiant ou secret incorrect")
                        .asRuntimeException());
    }

    public void verifierDroitReservation(AgencePartenaire agence) {

        if (!agence.reservationAutorisee()) {
            throw Status.PERMISSION_DENIED
                    .withDescription("Agence non autorisee a reserver")
                    .asRuntimeException();
        }
    }
}