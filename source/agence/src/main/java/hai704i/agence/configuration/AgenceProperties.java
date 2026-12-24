package hai704i.agence.configuration;

import org.springframework.boot.context.properties.ConfigurationProperties;

import java.util.List;

@ConfigurationProperties(prefix = "agence")
public record AgenceProperties(
        String id,
        long deadlineMs,
        List<HotelProperties> hotels
) {

    public record HotelProperties(
            String id,
            String hote,
            int port,
            String secret
    ) {
    }
}
