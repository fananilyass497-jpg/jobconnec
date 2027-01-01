package ma.jobconnect.core.embauche;

import jakarta.annotation.security.RolesAllowed;
import jakarta.ejb.EJB;
import jakarta.ejb.Stateless;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import ma.jobconnect.core.candidature.Candidature;
import ma.jobconnect.core.candidature.PipelineEtape;
import ma.jobconnect.core.messaging.EvenementPublisher;

/** Valide l'embauche d'un candidat et publie l'événement EmbaucheValidee (F-14, JMS). */
@Stateless
public class EmbaucheService {

    @PersistenceContext(unitName = "jobconnectPU")
    EntityManager em;

    @EJB
    EvenementPublisher publisher;

    @RolesAllowed("RECRUTEUR")
    public void valider(Long candidatureId) {
        Candidature candidature = em.find(Candidature.class, candidatureId);
        if (candidature == null) {
            throw new IllegalArgumentException("Candidature introuvable : " + candidatureId);
        }
        candidature.avancerVers(PipelineEtape.EMBAUCHE);
        publisher.publierEmbauche(candidature.getId(), candidature.getProfil().getIdentite().getEmail());
    }
}
