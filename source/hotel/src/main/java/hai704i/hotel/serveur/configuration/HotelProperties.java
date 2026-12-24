package hai704i.hotel.serveur.configuration;

import org.springframework.boot.context.properties.ConfigurationProperties;

import java.util.List;

@ConfigurationProperties(prefix = "hotel")
public record HotelProperties(
        String id,
        String nom,
        String pays,
        String ville,
        String rue,
        String numero,
        int etoiles,
        long delaiMs,
        List<ChambreProperties> chambres,
        List<AgenceProperties> agences
) {

    public record ChambreProperties(
            String id,
            String type,
            int nombreLits,
            long prixNuitCentimes,
            String photo
    ) {
    }

    public record AgenceProperties(
            String id,
            String secret,
            int reductionPourcentage,
            boolean reservationAutorisee
    ) {
    }
}