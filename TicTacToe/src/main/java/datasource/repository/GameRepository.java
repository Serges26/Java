package datasource.repository;

import datasource.model.DsGame;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;
import domain.model.LeaderInfo;
import org.springframework.data.domain.Pageable;

import java.util.List;
import java.util.UUID;

public interface GameRepository extends CrudRepository<DsGame, UUID> {
    List<DsGame> findByModeAndStateType(String mode, String stateType);

    @Query("""
            select g from DsGame g
            where (g.firstPlayerUuid = :userUuid or g.secondPlayerUuid = :userUuid)
            and (
                g.stateType = 'DRAW'
                or (g.stateType = 'PLAYER_WIN' and g.stateUserUuid = :userUuid)
            )
            order by g.createdAt desc
            """)
    List<DsGame> findFinishedGamesByUserUuid(UUID userUuid);

    @Query("""
        select new domain.model.LeaderInfo(
            u.uuid,
            u.login,
            cast(sum(case when g.stateType = 'PLAYER_WIN' and g.stateUserUuid = u.uuid then 1 else 0 end) as double)
            /
            nullif(count(g.uuid), 0)
        )
        from DsUser u
        join DsGame g on g.firstPlayerUuid = u.uuid or g.secondPlayerUuid = u.uuid
        where g.stateType in ('DRAW', 'PLAYER_WIN')
        group by u.uuid, u.login
        order by
            cast(sum(case when g.stateType = 'PLAYER_WIN' and g.stateUserUuid = u.uuid then 1 else 0 end) as double)
            /
            nullif(count(g.uuid), 0)
            desc
        """)
    List<LeaderInfo> findLeaders(Pageable pageable);
}