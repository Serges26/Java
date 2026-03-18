package web.mapper;

import domain.model.DomainBoard;
import domain.model.DomainGame;
import web.model.WebBoard;
import web.model.WebGame;

public final class WebDomainMapper {

    private WebDomainMapper() {}

    public static DomainGame toDomain(WebGame web) {
        return new DomainGame(web.getUuid(), new DomainBoard(web.getBoard().getCells()));
    }

    public static WebGame toWeb(DomainGame domain) {
        return new WebGame(domain.getUuid(), new WebBoard(domain.getBoard().getCells()));
    }
}