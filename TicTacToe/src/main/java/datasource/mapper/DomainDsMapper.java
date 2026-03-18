package datasource.mapper;

import datasource.model.DsBoard;
import datasource.model.DsGame;
import domain.model.DomainBoard;
import domain.model.DomainGame;

public final class DomainDsMapper {

    private DomainDsMapper() {}

    public static DsGame toDs(DomainGame game) {
        return new DsGame(game.getUuid(), new DsBoard(game.getBoard().getCells()));
    }

    public static DomainGame toDomain(DsGame game) {
        return new DomainGame(game.getUuid(), new DomainBoard(game.getBoard().getCells()));
    }
}