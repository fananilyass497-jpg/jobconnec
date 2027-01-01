package ma.jobconnect.core.securite;

import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.junit.jupiter.api.Test;

/** S-12 : les en-têtes de sécurité sont posés avant de passer la main à la chaîne. */
class SecurityHeadersFilterTest {

    @Test
    void poseLesQuatreEnTetesDeSecurite() throws Exception {
        SecurityHeadersFilter filtre = new SecurityHeadersFilter();
        ServletRequest requete = mock(ServletRequest.class);
        HttpServletResponse reponse = mock(HttpServletResponse.class);
        FilterChain chaine = mock(FilterChain.class);

        filtre.doFilter(requete, reponse, chaine);

        verify(reponse).setHeader(eq("Content-Security-Policy"), eq(SecurityHeadersFilter.CONTENT_SECURITY_POLICY));
        verify(reponse).setHeader("X-Content-Type-Options", "nosniff");
        verify(reponse).setHeader("X-Frame-Options", "DENY");
        verify(reponse).setHeader(eq("Strict-Transport-Security"), eq(SecurityHeadersFilter.STRICT_TRANSPORT_SECURITY));
        verify(chaine).doFilter(requete, reponse);
    }
}
