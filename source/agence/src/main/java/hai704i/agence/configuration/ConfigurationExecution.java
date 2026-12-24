package hai704i.agence.configuration;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

@Configuration
public class ConfigurationExecution {

    // Execution parallele des appels vers les hotels
    @Bean(destroyMethod = "close")
    public ExecutorService executeurHotels() {

        return Executors.newVirtualThreadPerTaskExecutor();
    }
}