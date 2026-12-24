package hai704i.comparateur.domaine;

import java.time.LocalDate;

public record RechercheSejour(
        LocalDate dateArrivee,
        LocalDate dateDepart,
        int nombrePersonnes,
        Long prixMaxCentimes
) {

    public RechercheSejour {

        if (dateArrivee == null || dateDepart == null) {
            throw new IllegalArgumentException(
                    "Les dates du sejour sont obligatoires"
            );
        }

        if (!dateDepart.isAfter(dateArrivee)) {
            throw new IllegalArgumentException(
                    "La date de depart doit etre apres la date d'arrivee"
            );
        }

        if (nombrePersonnes <= 0) {
            throw new IllegalArgumentException(
                    "Le nombre de personnes doit etre positif"
            );
        }

        if (prixMaxCentimes != null && prixMaxCentimes < 0) {
            throw new IllegalArgumentException(
                    "Le budget maximum ne peut pas etre negatif"
            );
        }
    }
}