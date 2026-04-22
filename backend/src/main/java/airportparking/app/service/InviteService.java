package airportparking.app.service;

import airportparking.app.database.entity.Invite;
import airportparking.app.database.repository.InviteRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
public class InviteService {

    private final InviteRepository inviteRepository;

    public InviteService(InviteRepository inviteRepository) {
        this.inviteRepository = inviteRepository;
    }

    public Invite createInvite(String email, int expiresInDays) {
        String normalised = email.toLowerCase();

        if (inviteRepository.findPendingByEmail(normalised, Instant.now()).isPresent()) {
            throw new RuntimeException("A pending invite already exists for: " + normalised);
        }

        Invite invite = new Invite();
        invite.setEmail(normalised);
        invite.setToken(UUID.randomUUID().toString());
        invite.setExpiresAt(Instant.now().plus(expiresInDays, ChronoUnit.DAYS));
        return inviteRepository.save(invite);
    }

    public Optional<Invite> findPendingByEmail(String email) {
        return inviteRepository.findPendingByEmail(email.toLowerCase(), Instant.now());
    }

    public List<Invite> findAll() {
        return inviteRepository.findAllByOrderByCreatedAtDesc();
    }

    @Transactional
    public void revokeByToken(String token) {
        Invite invite = inviteRepository.findByToken(token)
                .orElseThrow(() -> new RuntimeException("Invite not found: " + token));
        inviteRepository.delete(invite);
    }

    @Transactional
    public void consumeInvite(Invite invite) {
        invite.setUsedAt(Instant.now());
        inviteRepository.save(invite);
    }
}
