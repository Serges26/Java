package di;

import datasource.repository.GameRepository;
import datasource.repository.InMemoryGameRepository;
import datasource.service.GameServiceImpl;
import datasource.storage.InMemoryGameStorage;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class AppConfig {

    @Bean
    public InMemoryGameStorage inMemoryGameStorage() {
        return new InMemoryGameStorage();
    }

    @Bean
    public GameRepository gameRepository(InMemoryGameStorage storage) {
        return new InMemoryGameRepository(storage);
    }

    @Bean
    public GameServiceImpl gameService(GameRepository repository) {
        return new GameServiceImpl(repository);
    }
}