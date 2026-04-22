package airportparking.app.database.repository;

import airportparking.app.database.entity.Invite;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface InviteRepository extends JpaRepository<Invite, UUID> {

    Optional<Invite> findByToken(String token);

    @Query("SELECT i FROM Invite i WHERE i.email = :email AND i.usedAt IS NULL AND i.expiresAt > :now")
    Optional<Invite> findPendingByEmail(@Param("email") String email, @Param("now") Instant now);

    List<Invite> findAllByOrderByCreatedAtDesc();
}
