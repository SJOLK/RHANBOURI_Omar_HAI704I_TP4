package hai704i.comparateur.configuration;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

@Configuration
public class ConfigurationExecution {

    @Bean(destroyMethod = "close")
    public ExecutorService executeurAgences() {
        return Executors.newVirtualThreadPerTaskExecutor();
    }
}