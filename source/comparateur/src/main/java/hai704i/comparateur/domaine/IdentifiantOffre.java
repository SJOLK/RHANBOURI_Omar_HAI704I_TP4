package hai704i.comparateur.domaine;

public record IdentifiantOffre(
        String idAgence,
        String idOffre
) {

    public IdentifiantOffre {

        if (idAgence == null || idAgence.isBlank()) {
            throw new IllegalArgumentException(
                    "L'identifiant de l'agence est obligatoire"
            );
        }

        if (idOffre == null || idOffre.isBlank()) {
            throw new IllegalArgumentException(
                    "L'identifiant de l'offre est obligatoire"
            );
        }
    }
}