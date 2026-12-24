package hai704i.comparateur.configuration;

import org.springframework.boot.context.properties.ConfigurationProperties;

import java.util.List;

@ConfigurationProperties(prefix = "comparateur")
public record ComparateurProperties(
        long deadlineMs,
        List<AgenceProperties> agences
) {

    public record AgenceProperties(
            String id,
            String hote,
            int port
    ) {
    }
}