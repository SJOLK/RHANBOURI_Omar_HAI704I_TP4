package hai704i.comparateur.domaine;

public record EchecDistant(
        String idAgence,
        String idHotel,
        CauseEchec cause,
        String message
) {
}