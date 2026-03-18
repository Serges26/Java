package datasource.repository;

import datasource.model.DsGame;
import datasource.storage.InMemoryGameStorage;

import java.util.Optional;
import java.util.UUID;

public class InMemoryGameRepository implements GameRepository {

    private final InMemoryGameStorage storage;

    public InMemoryGameRepository(InMemoryGameStorage storage) {
        this.storage = storage;
    }

    @Override
    public Optional<DsGame> findById(UUID uuid) {
        return Optional.ofNullable(storage.get(uuid));
    }

    @Override
    public void save(DsGame game) {
        storage.put(game);
    }
}