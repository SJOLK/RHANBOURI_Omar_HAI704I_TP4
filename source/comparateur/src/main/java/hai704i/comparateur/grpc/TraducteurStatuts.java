package hai704i.comparateur.grpc;

import hai704i.comparateur.domaine.CauseEchec;
import hai704i.comparateur.domaine.EchecDistant;
import hai704i.comparateur.domaine.ExceptionDistante;

import io.grpc.Status;
import io.grpc.StatusRuntimeException;

public final class TraducteurStatuts {

    private TraducteurStatuts() {
    }

    // Traduction des echecs des agences
    public static ExceptionDistante traduire(
            String idAgence,
            StatusRuntimeException exception
    ) {

        Status status = exception.getStatus();

        CauseEchec cause = switch (status.getCode()) {

            case INVALID_ARGUMENT ->
                    CauseEchec.DEMANDE_INVALIDE;

            case DEADLINE_EXCEEDED ->
                    CauseEchec.AGENCE_TROP_LENTE;

            case UNAVAILABLE ->
                    CauseEchec.AGENCE_INJOIGNABLE;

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

            case UNAUTHENTICATED ->
                    CauseEchec.AUTHENTIFICATION_REFUSEE;

            case INTERNAL ->
                    CauseEchec.ERREUR_INTERNE_AGENCE;

            default ->
                    CauseEchec.ERREUR_DISTANTE_INCONNUE;
        };

        String message = switch (cause) {

            case AGENCE_TROP_LENTE ->
                    "Le delai de reponse de l'agence est depasse";

            case AGENCE_INJOIGNABLE ->
                    "Le service distant est actuellement injoignable";

            case ERREUR_INTERNE_AGENCE ->
                    "Une erreur interne est survenue dans le service distant";

            default -> status.getDescription() != null
                    ? status.getDescription()
                    : cause.name();
        };

        return new ExceptionDistante(
                new EchecDistant(
                        idAgence,
                        null,
                        cause,
                        message
                )
        );
    }
}