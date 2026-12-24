package hai704i.hotel.serveur.domaine;

public record AgencePartenaire(
        String id,
        String secret,
        int reductionPourcentage,
        boolean reservationAutorisee
) {
}