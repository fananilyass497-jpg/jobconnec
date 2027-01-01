package ma.jobconnect.core.securite;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.security.enterprise.authentication.mechanism.http.OpenIdAuthenticationMechanismDefinition;
import jakarta.security.enterprise.authorization.DeclareRoles;

/**
 * Fournisseur d'identité Keycloak en OpenID Connect (S-01, S-02).
 * Les valeurs viennent de l'environnement (.env), jamais écrites dans le code (S-16).
 */
@ApplicationScoped
@DeclareRoles({"ADMIN", "RECRUTEUR", "MANAGER_ENTREPRISE", "EVALUATEUR",
        "CHARGE_CONFORMITE", "COMPTABLE", "CANDIDAT"})
@OpenIdAuthenticationMechanismDefinition(
        providerURI = "#{systemEnvironment['KEYCLOAK_ISSUER']}",
        clientId = "#{systemEnvironment['KEYCLOAK_CLIENT_ID']}",
        clientSecret = "#{systemEnvironment['KEYCLOAK_CLIENT_SECRET']}",
        redirectURI = "#{systemEnvironment['KEYCLOAK_REDIRECT_URI']}")
public class SecurityConfig {
}
