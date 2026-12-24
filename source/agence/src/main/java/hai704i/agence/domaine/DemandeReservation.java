package hai704i.agence.domaine;

public record DemandeReservation(
        String idOffre,
        RechercheHotel sejour,
        String nomClient,
        String prenomClient,
        String cleIdempotence
) {

    public DemandeReservation {

        IdentifiantOffre.analyser(idOffre);

        if (sejour == null) {

            throw new IllegalArgumentException(
                    "Le sejour est obligatoire"
            );
        }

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

        if (cleIdempotence == null
                || cleIdempotence.isBlank()) {

            throw new IllegalArgumentException(
                    "La cle d'idempotence est obligatoire"
            );
        }
    }
}
