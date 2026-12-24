package hai704i.comparateur.domaine;

import java.time.LocalDate;

public record DemandeReservation(
        IdentifiantOffre identifiant,
        LocalDate dateArrivee,
        LocalDate dateDepart,
        int nombrePersonnes,
        String nomClient,
        String prenomClient,
        String cleIdempotence
) {

    public DemandeReservation {

        if (identifiant == null) {
            throw new IllegalArgumentException(
                    "L'offre est obligatoire"
            );
        }

        new RechercheSejour(
                dateArrivee,
                dateDepart,
                nombrePersonnes,
                null
        );

        if (nomClient == null || nomClient.isBlank()) {
            throw new IllegalArgumentException(
                    "Le nom du client est obligatoire"
            );
        }

        if (prenomClient == null || prenomClient.isBlank()) {
            throw new IllegalArgumentException(
                    "Le prenom du client est obligatoire"
            );
        }

        if (cleIdempotence == null || cleIdempotence.isBlank()) {
            throw new IllegalArgumentException(
                    "La cle d'idempotence est obligatoire"
            );
        }
    }
}