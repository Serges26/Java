package datasource.service;

import datasource.mapper.UserDsMapper;
import datasource.model.DsUser;
import datasource.repository.UserRepository;
import domain.model.DomainUser;
import domain.model.Role;
import domain.service.UserService;
import org.springframework.stereotype.Service;

import java.util.Optional;
import java.util.UUID;
import java.util.List;

@Service
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;

    public UserServiceImpl(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @Override
    public boolean createUser(String login, String password) {
        if (userRepository.findByLogin(login).isPresent()) {
            return false;
        }

        DsUser user = new DsUser(UUID.randomUUID(), login, password, List.of(Role.USER));
        userRepository.save(user);
        return true;
    }

    @Override
    public Optional<DomainUser> findByLogin(String login) {
        return userRepository.findByLogin(login).map(UserDsMapper::toDomain);
    }

    @Override
    public Optional<DomainUser> findByLoginAndPassword(String login, String password) {
        return userRepository.findByLoginAndPassword(login, password)
                .map(UserDsMapper::toDomain);
    }

    @Override
    public Optional<DomainUser> findByUuid(UUID uuid) {
        return userRepository.findById(uuid).map(UserDsMapper::toDomain);
    }
}