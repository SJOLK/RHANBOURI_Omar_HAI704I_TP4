package hai704i.agence.domaine;

public record IdentifiantOffre(
        String idHotel,
        String idOffreLocale
) {

    public IdentifiantOffre {

        if (idHotel == null || idHotel.isBlank()) {

            throw new IllegalArgumentException(
                    "L'identifiant de l'hotel est obligatoire"
            );
        }

        if (idOffreLocale == null || idOffreLocale.isBlank()) {

            throw new IllegalArgumentException(
                    "L'identifiant local de l'offre est obligatoire"
            );
        }

        if (idHotel.contains(":")) {

            throw new IllegalArgumentException(
                    "Identifiant d'hotel invalide"
            );
        }
    }

    // Identification de l'hotel et de son offre
    public static IdentifiantOffre analyser(
            String identifiant
    ) {

        if (identifiant == null || identifiant.isBlank()) {

            throw new IllegalArgumentException(
                    "L'identifiant de l'offre est obligatoire"
            );
        }

        String[] parties = identifiant.split(":", 2);

        if (parties.length != 2) {

            throw new IllegalArgumentException(
                    "Identifiant composite invalide"
            );
        }

        return new IdentifiantOffre(
                parties[0],
                parties[1]
        );
    }

    // Reconstruction de l'identifiant de l'offre
    public String composite() {

        return idHotel + ":" + idOffreLocale;
    }
}
