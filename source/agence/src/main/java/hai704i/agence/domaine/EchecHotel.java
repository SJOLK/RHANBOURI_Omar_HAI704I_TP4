package hai704i.agence.domaine;

public record EchecHotel(
        String idHotel,
        CauseEchec cause,
        String statut,
        String message
) {
}
