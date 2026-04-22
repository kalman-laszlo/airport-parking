package airportparking.app.database.entity;

import jakarta.persistence.CollectionTable;
import jakarta.persistence.Column;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.Table;

import java.util.Set;

@Entity
@Table(name = "users")
public class User extends AbstractEntity {

    @Column(nullable = false, unique = true)
    private String email;

    // Null for OAuth2 users
    @Column(nullable = true)
    private String password;

    @Column(nullable = true)
    private String displayName;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private AuthProviderType provider = AuthProviderType.LOCAL;

    // Subject ID from the OAuth2 provider (null for LOCAL users)
    private String providerId;

    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name = "user_roles", joinColumns = @JoinColumn(name = "user_id"))
    @Enumerated(EnumType.STRING)
    @Column(name = "role")
    private Set<Role> roles;

    public User() {}

    public User(String email, String password, String displayName, Set<Role> roles) {
        this.email = email;
        this.password = password;
        this.displayName = displayName;
        this.provider = AuthProviderType.LOCAL;
        this.roles = roles;
    }

    public User(String email, AuthProviderType provider, String providerId, String displayName, Set<Role> roles) {
        this.email = email;
        this.password = null;
        this.provider = provider;
        this.providerId = providerId;
        this.displayName = displayName;
        this.roles = roles;
    }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }

    public String getDisplayName() { return displayName; }
    public void setDisplayName(String displayName) { this.displayName = displayName; }

    public AuthProviderType getProvider() { return provider; }
    public void setProvider(AuthProviderType provider) { this.provider = provider; }

    public String getProviderId() { return providerId; }
    public void setProviderId(String providerId) { this.providerId = providerId; }

    public Set<Role> getRoles() { return roles; }
    public void setRoles(Set<Role> roles) { this.roles = roles; }

    @Column(nullable = false)
    private String language = "hu";

    public String getLanguage() { return language; }
    public void setLanguage(String language) { this.language = language; }
}
