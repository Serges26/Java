package datasource.storage;

import datasource.model.DsGame;

import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public class InMemoryGameStorage {
    private final ConcurrentHashMap<UUID, DsGame> games = new ConcurrentHashMap<>();

    public DsGame get(UUID uuid) {
        return games.get(uuid);
    }

    public void put(DsGame game) {
        games.put(game.getUuid(), game);
    }
}