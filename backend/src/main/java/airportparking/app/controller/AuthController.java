package airportparking.app.controller;

import airportparking.app.api.AuthApi;
import airportparking.app.database.entity.AuthProviderType;
import airportparking.app.database.entity.RefreshToken;
import airportparking.app.database.entity.Role;
import airportparking.app.database.entity.User;
import airportparking.app.database.repository.UserRepository;
import airportparking.app.dto.AuthResponse;
import airportparking.app.dto.LoginRequest;
import airportparking.app.dto.RefreshTokenRequest;
import airportparking.app.dto.UpdateProfileRequest;
import airportparking.app.dto.UserInfo;
import airportparking.app.exception.BadRequestException;
import airportparking.app.security.JwtUtils;
import airportparking.app.service.RefreshTokenService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@RestController
public class AuthController implements AuthApi {

    private final AuthenticationManager authenticationManager;
    private final UserRepository userRepository;
    private final JwtUtils jwtUtils;
    private final RefreshTokenService refreshTokenService;

    public AuthController(AuthenticationManager authenticationManager,
                          UserRepository userRepository,
                          JwtUtils jwtUtils,
                          RefreshTokenService refreshTokenService) {
        this.authenticationManager = authenticationManager;
        this.userRepository = userRepository;
        this.jwtUtils = jwtUtils;
        this.refreshTokenService = refreshTokenService;
    }

    @Override
    public ResponseEntity<AuthResponse> login(LoginRequest loginRequest) {
        String email = loginRequest.getEmail().toLowerCase();

        userRepository.findByEmail(email).ifPresent(user -> {
            if (user.getProvider() != AuthProviderType.LOCAL) {
                throw new BadRequestException(
                        "This account uses " + user.getProvider() + " sign-in. Use that provider instead.");
            }
        });

        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(email, loginRequest.getPassword()));
        SecurityContextHolder.getContext().setAuthentication(authentication);

        User user = userRepository.findByEmail(email).orElseThrow();
        String accessToken = jwtUtils.generateAccessToken(authentication);
        RefreshToken refreshToken = refreshTokenService.createRefreshToken(user);

        return ResponseEntity.ok(new AuthResponse()
                .accessToken(accessToken)
                .refreshToken(refreshToken.getToken())
                .tokenType("Bearer")
                .email(user.getEmail()));
    }

    @Override
    public ResponseEntity<AuthResponse> refreshToken(RefreshTokenRequest refreshTokenRequest) {
        RefreshToken oldToken = refreshTokenService.findByToken(refreshTokenRequest.getRefreshToken())
                .orElseThrow(() -> new BadRequestException("Refresh token not found."));
        RefreshToken newToken = refreshTokenService.rotateRefreshToken(
                refreshTokenService.verifyExpiration(oldToken));

        User user = newToken.getUser();
        List<String> roles = user.getRoles().stream().map(Role::name).collect(Collectors.toList());
        String accessToken = jwtUtils.generateAccessToken(user.getId(), roles);

        return ResponseEntity.ok(new AuthResponse()
                .accessToken(accessToken)
                .refreshToken(newToken.getToken())
                .tokenType("Bearer")
                .email(user.getEmail()));
    }

    @Override
    public ResponseEntity<Void> logout() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth != null) {
            try {
                UUID userId = UUID.fromString(auth.getName());
                userRepository.findById(userId).ifPresent(refreshTokenService::deleteByUser);
            } catch (IllegalArgumentException ignored) {
                // Non-UUID principal (e.g. anonymous) — nothing to revoke
            }
        }
        SecurityContextHolder.clearContext();
        return ResponseEntity.ok().build();
    }

    @Override
    public ResponseEntity<UserInfo> me() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        UUID userId = UUID.fromString(auth.getName());
        User user = userRepository.findById(userId).orElseThrow();
        return ResponseEntity.ok(toUserInfo(user));
    }

    @Override
    public ResponseEntity<UserInfo> updateProfile(UpdateProfileRequest request) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        UUID userId = UUID.fromString(auth.getName());
        User user = userRepository.findById(userId).orElseThrow();
        if (request.getLanguage() != null) {
            user.setLanguage(request.getLanguage().getValue());
        }
        user = userRepository.save(user);
        return ResponseEntity.ok(toUserInfo(user));
    }

    private UserInfo toUserInfo(User user) {
        List<String> roles = user.getRoles().stream().map(Role::name).collect(Collectors.toList());
        return new UserInfo()
                .id(user.getId())
                .email(user.getEmail())
                .displayName(user.getDisplayName())
                .roles(roles)
                .language(user.getLanguage());
    }
}
