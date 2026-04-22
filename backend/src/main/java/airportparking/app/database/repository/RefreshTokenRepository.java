package airportparking.app.database.repository;

import airportparking.app.database.entity.RefreshToken;
import airportparking.app.database.entity.User;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface RefreshTokenRepository extends JpaRepository<RefreshToken, UUID> {
    // FETCH graph: user + user.roles loaded in one query; entity stays usable after session closes
    @EntityGraph(attributePaths = {"user", "user.roles"})
    Optional<RefreshToken> findByToken(String token);
    void deleteByUser(User user);
}
