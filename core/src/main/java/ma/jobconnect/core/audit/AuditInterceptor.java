package ma.jobconnect.core.audit;

import jakarta.annotation.Priority;
import jakarta.inject.Inject;
import jakarta.interceptor.AroundInvoke;
import jakarta.interceptor.Interceptor;
import jakarta.interceptor.InvocationContext;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.security.enterprise.SecurityContext;

import java.time.LocalDateTime;

/**
 * Intercepteur @AroundInvoke : enregistre chaque appel réussi d'une méthode @Audited.
 * TODO : l'adresse IP vient de HttpServletRequest (couche web) ; non renseignée ici.
 */
@Audited
@Interceptor
@Priority(Interceptor.Priority.APPLICATION + 10)
public class AuditInterceptor {

    @PersistenceContext(unitName = "jobconnectPU")
    EntityManager em;

    @Inject
    SecurityContext securite;

    @AroundInvoke
    public Object auditer(InvocationContext contexte) throws Exception {
        Object resultat = contexte.proceed();
        String action = contexte.getMethod().getDeclaringClass().getSimpleName()
                + "." + contexte.getMethod().getName();
        String utilisateur = securite != null && securite.getCallerPrincipal() != null
                ? securite.getCallerPrincipal().getName()
                : "anonyme";
        em.persist(new AuditLog(utilisateur, action, LocalDateTime.now(), null));
        return resultat;
    }
}
