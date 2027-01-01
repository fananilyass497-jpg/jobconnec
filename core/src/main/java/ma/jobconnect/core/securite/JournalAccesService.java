package ma.jobconnect.core.securite;

import jakarta.ejb.Stateless;
import jakarta.ejb.TransactionAttribute;
import jakarta.ejb.TransactionAttributeType;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import java.time.LocalDateTime;
import ma.jobconnect.core.audit.AuditLog;

/** Journalise les refus d'accès (S-07). */
@Stateless
public class JournalAccesService {

    @PersistenceContext(unitName = "jobconnectPU")
    EntityManager em;

    /**
     * Transaction séparée : le refus reste journalisé même si la transaction appelante est annulée
     * par l'exception d'accès refusé.
     */
    @TransactionAttribute(TransactionAttributeType.REQUIRES_NEW)
    public void refus(String utilisateur, String cible) {
        em.persist(new AuditLog(utilisateur, "ACCES_REFUSE " + cible, LocalDateTime.now(), null));
    }
}
