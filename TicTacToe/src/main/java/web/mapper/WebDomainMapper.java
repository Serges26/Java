package web.mapper;

import domain.model.DomainBoard;
import domain.model.DomainGame;
import domain.model.GameState;
import domain.model.GameStateType;
import domain.model.GameMode;
import domain.model.PlayerMark;
import web.model.WebBoard;
import web.model.WebGame;

public final class WebDomainMapper {

    private WebDomainMapper() {
    }

    public static WebGame toWeb(DomainGame game) {
        WebGame webGame = new WebGame(
                game.getUuid(),
                new WebBoard(game.getBoard().getCells()),
                game.getMode() == null ? null : game.getMode().name(),
                game.getFirstPlayerUuid(),
                game.getSecondPlayerUuid(),
                game.getFirstPlayerMark() == null ? null : game.getFirstPlayerMark().name(),
                game.getSecondPlayerMark() == null ? null : game.getSecondPlayerMark().name(),
                game.getState() == null ? null : game.getState().getType().name(),
                game.getState() == null ? null : game.getState().getUserUuid()
        );

        webGame.setCreatedAt(game.getCreatedAt());

        return webGame;
    }

    public static DomainGame toDomain(WebGame game) {
        DomainGame domainGame = new DomainGame(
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

        domainGame.setCreatedAt(game.getCreatedAt());

        return domainGame;
    }
}