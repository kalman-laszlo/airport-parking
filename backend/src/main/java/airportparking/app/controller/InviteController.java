package airportparking.app.controller;

import airportparking.app.api.AdminApi;
import airportparking.app.database.entity.Invite;
import airportparking.app.dto.InviteRequest;
import airportparking.app.dto.InviteResponse;
import airportparking.app.dto.MessageResponse;
import airportparking.app.service.InviteService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.RestController;

import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.List;
import java.util.stream.Collectors;

@RestController
@PreAuthorize("hasRole('ADMIN')")
public class InviteController implements AdminApi {

    private static final int DEFAULT_EXPIRY_DAYS = 7;

    private final InviteService inviteService;

    public InviteController(InviteService inviteService) {
        this.inviteService = inviteService;
    }

    @Override
    public ResponseEntity<InviteResponse> createInvite(InviteRequest request) {
        int days = request.getExpiresInDays() != null ? request.getExpiresInDays() : DEFAULT_EXPIRY_DAYS;
        Invite invite = inviteService.createInvite(request.getEmail(), days);
        return ResponseEntity.ok(toResponse(invite));
    }

    @Override
    public ResponseEntity<List<InviteResponse>> listInvites() {
        List<InviteResponse> list = inviteService.findAll().stream()
                .map(this::toResponse)
                .collect(Collectors.toList());
        return ResponseEntity.ok(list);
    }

    @Override
    public ResponseEntity<MessageResponse> revokeInvite(String token) {
        inviteService.revokeByToken(token);
        return ResponseEntity.ok(new MessageResponse().message("Invite revoked."));
    }

    private InviteResponse toResponse(Invite invite) {
        return new InviteResponse()
                .token(invite.getToken())
                .email(invite.getEmail())
                .expiresAt(OffsetDateTime.ofInstant(invite.getExpiresAt(), ZoneOffset.UTC))
                .usedAt(invite.getUsedAt() != null ? OffsetDateTime.ofInstant(invite.getUsedAt(), ZoneOffset.UTC) : null);
    }
}
