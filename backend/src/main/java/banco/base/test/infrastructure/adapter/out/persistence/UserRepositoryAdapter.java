package banco.base.test.infrastructure.adapter.out.persistence;

import banco.base.test.application.port.out.UserRepositoryPort;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.Optional;

@Component
@RequiredArgsConstructor
public class UserRepositoryAdapter implements UserRepositoryPort {

    private final UserMongoRepository userMongoRepository;

    @Override
    public Optional<UserAuthRecord> findByUsername(String username) {
        return userMongoRepository.findByUsername(username)
                .map(user -> new UserAuthRecord(user.getUsername(), user.getPassword(), user.getRole()));
    }
}
