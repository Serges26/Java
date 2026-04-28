package datasource.repository;

import datasource.model.DsGame;
import org.springframework.data.repository.CrudRepository;

import java.util.List;
import java.util.UUID;

public interface GameRepository extends CrudRepository<DsGame, UUID> {
    List<DsGame> findByModeAndStateType(String mode, String stateType);
}