package hai704i.hotel.serveur.domaine;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

public record Sejour(
        LocalDate arrivee,
        LocalDate depart,
        int nombrePersonnes
) {

    public Sejour {
        if (arrivee == null || depart == null) {
            throw new IllegalArgumentException(
                    "Les dates sont obligatoires"
            );
        }

        if (!depart.isAfter(arrivee)) {
            throw new IllegalArgumentException(
                    "La date de depart doit etre apres la date d'arrivee"
            );
        }

        if (nombrePersonnes <= 0) {
            throw new IllegalArgumentException(
                    "Le nombre de personnes doit etre positif"
            );
        }
    }

    public long nombreNuits() {
        return ChronoUnit.DAYS.between(arrivee, depart);
    }
}