package datasource.mapper;

import datasource.model.DsUser;
import domain.model.DomainUser;

public final class UserDsMapper {

    private UserDsMapper() {
    }

    public static DsUser toDs(DomainUser user) {
        return new DsUser(
                user.getUuid(),
                user.getLogin(),
                user.getPassword(),
                user.getRoles()
        );
    }

    public static DomainUser toDomain(DsUser user) {
        return new DomainUser(
                user.getUuid(),
                user.getLogin(),
                user.getPassword(),
                user.getRoles()
        );
    }
}