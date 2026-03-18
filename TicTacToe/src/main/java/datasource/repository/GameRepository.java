package datasource.repository;

import datasource.model.DsGame;

import java.util.Optional;
import java.util.UUID;

public interface GameRepository {
    Optional<DsGame> findById(UUID uuid);
    void save(DsGame game);
}