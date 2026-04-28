package datasource.repository;

import datasource.model.DsUser;
import org.springframework.data.repository.CrudRepository;

import java.util.Optional;
import java.util.UUID;

public interface UserRepository extends CrudRepository<DsUser, UUID> {
    Optional<DsUser> findByLogin(String login);
    Optional<DsUser> findByLoginAndPassword(String login, String password);
}