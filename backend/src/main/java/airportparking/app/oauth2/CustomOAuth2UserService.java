package airportparking.app.oauth2;

import airportparking.app.database.entity.AuthProviderType;
import airportparking.app.database.entity.Invite;
import airportparking.app.database.entity.Role;
import airportparking.app.database.entity.User;
import airportparking.app.database.repository.UserRepository;
import airportparking.app.service.InviteService;
import org.springframework.security.oauth2.client.userinfo.DefaultOAuth2UserService;
import org.springframework.security.oauth2.client.userinfo.OAuth2UserRequest;
import org.springframework.security.oauth2.core.OAuth2AuthenticationException;
import org.springframework.security.oauth2.core.OAuth2Error;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.stereotype.Service;

import java.util.Set;

@Service
public class CustomOAuth2UserService extends DefaultOAuth2UserService {

    private final UserRepository userRepository;
    private final InviteService inviteService;

    public CustomOAuth2UserService(UserRepository userRepository, InviteService inviteService) {
        this.userRepository = userRepository;
        this.inviteService = inviteService;
    }

    protected OAuth2User fetchOAuth2User(OAuth2UserRequest userRequest) {
        return super.loadUser(userRequest);
    }

    @Override
    public OAuth2User loadUser(OAuth2UserRequest userRequest) throws OAuth2AuthenticationException {
        OAuth2User oAuth2User = fetchOAuth2User(userRequest);

        String registrationId = userRequest.getClientRegistration().getRegistrationId();
        AuthProviderType provider = AuthProviderType.valueOf(registrationId.toUpperCase());

        String rawEmail = oAuth2User.getAttribute("email");
        if (rawEmail == null || rawEmail.isBlank()) {
            throw oauth2Error("email_not_found",
                    "Email address not provided by " + registrationId + ". Check your privacy settings.");
        }
        String email = rawEmail.toLowerCase();

        User user = userRepository.findByEmail(email)
                .map(existing -> {
                    if (existing.getProvider() != provider) {
                        throw oauth2Error("provider_mismatch",
                                "This email is registered with " + existing.getProvider()
                                        + ". Please use that login method instead.");
                    }
                    return existing;
                })
                .orElseGet(() -> registerNewOAuth2User(oAuth2User, email, provider));

        return new CustomOAuth2UserPrincipal(user, oAuth2User.getAttributes());
    }

    private User registerNewOAuth2User(OAuth2User oAuth2User, String email, AuthProviderType provider) {
        Invite invite = inviteService.findPendingByEmail(email)
                .orElseThrow(() -> oauth2Error("invite_required",
                        "No valid invitation found for " + email + ". Please contact an admin."));

        String displayName = deriveDisplayName(oAuth2User, email);
        String providerId = oAuth2User.getName();

        User user = new User(email, provider, providerId, displayName, Set.of(Role.ROLE_USER));
        userRepository.save(user);

        inviteService.consumeInvite(invite);
        return user;
    }

    private String deriveDisplayName(OAuth2User oAuth2User, String email) {
        String name = oAuth2User.getAttribute("name");
        if (name != null && !name.isBlank()) {
            return name;
        }
        return email.split("@")[0];
    }

    private OAuth2AuthenticationException oauth2Error(String code, String description) {
        return new OAuth2AuthenticationException(new OAuth2Error(code, description, null));
    }
}
