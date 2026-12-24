package hai704i.agence.grpc;

import hai704i.agence.domaine.CauseEchec;
import hai704i.agence.domaine.EchecHotel;
import hai704i.agence.domaine.ExceptionHotel;
import io.grpc.Status;
import io.grpc.StatusRuntimeException;

public final class TraducteurStatuts {

    private TraducteurStatuts() {
    }

    // Traduction des echecs distants
    public static ExceptionHotel traduire(
            String idHotel,
            StatusRuntimeException exception
    ) {

        Status status = exception.getStatus();

        CauseEchec cause = switch (status.getCode()) {

            case INVALID_ARGUMENT ->
                    CauseEchec.DEMANDE_INVALIDE;

            case DEADLINE_EXCEEDED ->
                    CauseEchec.HOTEL_TROP_LENT;

            case NOT_FOUND ->
                    CauseEchec.OFFRE_INTROUVABLE;

            case ALREADY_EXISTS ->
                    CauseEchec.CONFLIT_IDEMPOTENCE;

            case PERMISSION_DENIED ->
                    CauseEchec.OPERATION_NON_AUTORISEE;

            case FAILED_PRECONDITION ->
                    CauseEchec.RESERVATION_IMPOSSIBLE;

            case CANCELLED ->
                    CauseEchec.APPEL_ANNULE;

            case INTERNAL ->
                    CauseEchec.ERREUR_INTERNE_HOTEL;

            case UNAVAILABLE ->
                    CauseEchec.HOTEL_INJOIGNABLE;

            case UNAUTHENTICATED ->
                    CauseEchec.AUTHENTIFICATION_REFUSEE;

            default ->
                    CauseEchec.ERREUR_DISTANTE_INCONNUE;
        };

        String message = switch (cause) {

            case HOTEL_TROP_LENT ->
                    "L'hotel n'a pas repondu dans le delai imparti";

            case HOTEL_INJOIGNABLE ->
                    "L'hotel est actuellement injoignable";

            case ERREUR_INTERNE_HOTEL ->
                    "Une erreur interne est survenue dans l'hotel";

            default -> status.getDescription() != null
                    ? status.getDescription()
                    : cause.name();
        };

        EchecHotel echec = new EchecHotel(
                idHotel,
                cause,
                status.getCode().name(),
                message
        );

        return new ExceptionHotel(echec);
    }

    // Transmission d'un echec au client de l'agence
    public static StatusRuntimeException versGrpc(
            ExceptionHotel exception
    ) {

        EchecHotel echec = exception.getEchec();

        Status status = switch (echec.cause()) {

            case DEMANDE_INVALIDE ->
                    Status.INVALID_ARGUMENT;

            case HOTEL_TROP_LENT ->
                    Status.DEADLINE_EXCEEDED;

            case OFFRE_INTROUVABLE ->
                    Status.NOT_FOUND;

            case CONFLIT_IDEMPOTENCE ->
                    Status.ALREADY_EXISTS;

            case OPERATION_NON_AUTORISEE ->
                    Status.PERMISSION_DENIED;

            case RESERVATION_IMPOSSIBLE ->
                    Status.FAILED_PRECONDITION;

            case APPEL_ANNULE ->
                    Status.CANCELLED;

            case HOTEL_INJOIGNABLE ->
                    Status.UNAVAILABLE;

            case AUTHENTIFICATION_REFUSEE ->
                    Status.UNAUTHENTICATED;

            case ERREUR_INTERNE_HOTEL,
                 ERREUR_DISTANTE_INCONNUE ->
                    Status.INTERNAL;
        };

        return status
                .withDescription(echec.message())
                .asRuntimeException();
    }

}
