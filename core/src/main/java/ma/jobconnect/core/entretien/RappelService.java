package ma.jobconnect.core.entretien;

import jakarta.ejb.Stateless;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;

import java.time.LocalDateTime;
import java.util.List;
import java.util.logging.Logger;

/**
 * F-10 : rappels automatiques à J-1 avant un entretien.
 * TODO : envoyer par email et SMS via le notification-service (événements JMS), partie B.
 */
@Stateless
public class RappelService {

    private static final Logger LOG = Logger.getLogger(RappelService.class.getName());

    @PersistenceContext(unitName = "jobconnectPU")
    EntityManager em;

    public int envoyerRappels(LocalDateTime maintenant) {
        List<Creneau> candidats = em.createQuery(
                        "select c from Creneau c where c.candidature is not null and c.rappelEnvoye = false",
                        Creneau.class)
                .getResultList();
        int envoyes = 0;
        for (Creneau creneau : candidats) {
            if (creneau.doitEtreRappele(maintenant)) {
                LOG.info("Rappel J-1 : entretien le " + creneau.getDebut()
                        + " pour la candidature " + creneau.getCandidature().getId());
                creneau.marquerRappelEnvoye();
                envoyes++;
            }
        }
        return envoyes;
    }
}
