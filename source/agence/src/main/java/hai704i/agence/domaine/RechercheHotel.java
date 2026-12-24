package hai704i.agence.domaine;

import java.time.LocalDate;

public record RechercheHotel(
        LocalDate dateArrivee,
        LocalDate dateDepart,
        int nombrePersonnes,
        Long prixMaxCentimes
) {

    public RechercheHotel {

        if (dateArrivee == null || dateDepart == null) {
            throw new IllegalArgumentException(
                    "Les dates sont obligatoires"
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
                    "Le prix maximum ne peut pas etre negatif"
            );
        }
    }
}
