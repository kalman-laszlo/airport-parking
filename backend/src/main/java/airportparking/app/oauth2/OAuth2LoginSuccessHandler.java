package airportparking.app.oauth2;

import airportparking.app.database.entity.RefreshToken;
import airportparking.app.database.entity.Role;
import airportparking.app.database.entity.User;
import airportparking.app.security.JwtUtils;
import airportparking.app.service.RefreshTokenService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.Authentication;
import org.springframework.security.web.authentication.AuthenticationSuccessHandler;
import org.springframework.stereotype.Component;
import org.springframework.web.util.UriComponentsBuilder;

import java.io.IOException;
import java.util.List;
import java.util.stream.Collectors;

@Component
public class OAuth2LoginSuccessHandler implements AuthenticationSuccessHandler {

    private static final Logger log = LoggerFactory.getLogger(OAuth2LoginSuccessHandler.class);

    private final JwtUtils jwtUtils;
    private final RefreshTokenService refreshTokenService;

    @Value("${app.frontend-url}")
    private String frontendUrl;

    public OAuth2LoginSuccessHandler(JwtUtils jwtUtils, RefreshTokenService refreshTokenService) {
        this.jwtUtils = jwtUtils;
        this.refreshTokenService = refreshTokenService;
    }

    @Override
    public void onAuthenticationSuccess(HttpServletRequest request,
                                        HttpServletResponse response,
                                        Authentication authentication) throws IOException {
        Object rawPrincipal = authentication.getPrincipal();
        if (!(rawPrincipal instanceof CustomOAuth2UserPrincipal principal)) {
            log.error("OAuth2 success handler received unexpected principal type: {}. " +
                      "Ensure 'openid' is NOT in the Google scope (application.yml).",
                      rawPrincipal.getClass().getName());
            String errorUrl = UriComponentsBuilder
                    .fromUriString(frontendUrl + "/login")
                    .queryParam("error", "OAuth2 login configuration error. Please contact support.")
                    .build().toUriString();
            response.sendRedirect(errorUrl);
            return;
        }
        User user = principal.getUser();

        List<String> roles = user.getRoles().stream()
                .map(Role::name)
                .collect(Collectors.toList());

        String accessToken = jwtUtils.generateAccessToken(user.getId(), roles);
        RefreshToken refresh = refreshTokenService.createRefreshToken(user);

        String redirectUrl = UriComponentsBuilder
                .fromUriString(frontendUrl + "/oauth2/callback")
                .queryParam("accessToken", accessToken)
                .queryParam("refreshToken", refresh.getToken())
                .build().toUriString();

        response.sendRedirect(redirectUrl);
    }
}
