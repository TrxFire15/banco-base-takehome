package banco.base.test.application.port.out;

import java.util.Optional;

public interface UserRepositoryPort {

    Optional<UserAuthRecord> findByUsername(String username);

    record UserAuthRecord(String username, String passwordHash, String role) {
    }
}
