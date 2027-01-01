package ma.jobconnect.core.entretien;

import jakarta.annotation.security.RolesAllowed;
import jakarta.ejb.Stateless;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import ma.jobconnect.core.audit.Audited;
import ma.jobconnect.core.candidature.Candidature;
import ma.jobconnect.core.candidature.PipelineEtape;

import java.util.List;

/** Enregistre l'avis du jury et applique la décision finale au pipeline (F-13). */
@Stateless
@RolesAllowed("EVALUATEUR")
public class AvisService {

    @PersistenceContext(unitName = "jobconnectPU")
    EntityManager em;

    /**
     * FAVORABLE fait passer la candidature en PROPOSITION ; DEFAVORABLE la refuse ;
     * A_REVOIR ne change pas l'étape. Les transitions interdites lèvent une exception.
     */
    @Audited
    public AvisJury enregistrer(Long creneauId, List<CritereNote> grille, DecisionFinale decision) {
        Creneau creneau = em.find(Creneau.class, creneauId);
        if (creneau == null) {
            throw new IllegalArgumentException("Créneau introuvable : " + creneauId);
        }
        Candidature candidature = creneau.getCandidature();
        if (candidature == null) {
            throw new IllegalStateException("Aucune candidature n'est rattachée à ce créneau");
        }

        AvisJury avis = new AvisJury(creneau, grille, decision);
        em.persist(avis);

        switch (decision) {
            case FAVORABLE -> candidature.avancerVers(PipelineEtape.PROPOSITION);
            case DEFAVORABLE -> candidature.avancerVers(PipelineEtape.REFUSEE);
            case A_REVOIR -> {
                // l'étape reste inchangée
            }
        }
        return avis;
    }
}
