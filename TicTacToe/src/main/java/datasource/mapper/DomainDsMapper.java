package datasource.mapper;

import datasource.model.DsBoard;
import datasource.model.DsGame;
import domain.model.*;

public final class DomainDsMapper {

    private DomainDsMapper() {
    }

    public static DsGame toDs(DomainGame game) {
        return new DsGame(
                game.getUuid(),
                new DsBoard(game.getBoard().getCells()),
                game.getMode() == null ? null : game.getMode().name(),
                game.getFirstPlayerUuid(),
                game.getSecondPlayerUuid(),
                game.getFirstPlayerMark() == null ? null : game.getFirstPlayerMark().name(),
                game.getSecondPlayerMark() == null ? null : game.getSecondPlayerMark().name(),
                game.getState() == null ? null : game.getState().getType().name(),
                game.getState() == null ? null : game.getState().getUserUuid()
        );
    }

    public static DomainGame toDomain(DsGame game) {
        return new DomainGame(
                game.getUuid(),
                new DomainBoard(game.getBoard().getCells()),
                game.getMode() == null ? null : GameMode.valueOf(game.getMode()),
                game.getFirstPlayerUuid(),
                game.getSecondPlayerUuid(),
                game.getFirstPlayerMark() == null ? null : PlayerMark.valueOf(game.getFirstPlayerMark()),
                game.getSecondPlayerMark() == null ? null : PlayerMark.valueOf(game.getSecondPlayerMark()),
                game.getStateType() == null ? null :
                        new GameState(
                                GameStateType.valueOf(game.getStateType()),
                                game.getStateUserUuid()
                        )
        );
    }
}