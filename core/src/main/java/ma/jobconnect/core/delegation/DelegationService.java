package ma.jobconnect.core.delegation;

import jakarta.ejb.Stateless;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import ma.jobconnect.core.audit.Audited;
import ma.jobconnect.core.offre.Offre;

import java.time.LocalDateTime;
import java.util.List;

/** Délégation de la gestion des offres entre recruteurs (F-35). Tracée dans le journal d'audit. */
@Stateless
public class DelegationService {

    @PersistenceContext(unitName = "jobconnectPU")
    EntityManager em;

    @Audited
    public Delegation deleguer(Long offreId, Long delegantId, Long delegueId,
                               LocalDateTime debut, LocalDateTime fin) {
        Offre offre = em.find(Offre.class, offreId);
        Recruteur delegant = em.find(Recruteur.class, delegantId);
        Recruteur delegue = em.find(Recruteur.class, delegueId);
        if (offre == null || delegant == null || delegue == null) {
            throw new IllegalArgumentException("Offre ou recruteur introuvable");
        }
        Delegation delegation = new Delegation(offre, delegant, delegue, debut, fin);
        em.persist(delegation);
        return delegation;
    }

    /** Vrai si le recruteur a une délégation active sur l'offre à l'instant donné. */
    public boolean peutGerer(Long recruteurId, Long offreId, LocalDateTime maintenant) {
        List<Delegation> delegations = em.createQuery(
                        "select d from Delegation d where d.delegue.id = :recruteur and d.offre.id = :offre",
                        Delegation.class)
                .setParameter("recruteur", recruteurId)
                .setParameter("offre", offreId)
                .getResultList();
        return delegations.stream().anyMatch(d -> d.estActive(maintenant));
    }
}
