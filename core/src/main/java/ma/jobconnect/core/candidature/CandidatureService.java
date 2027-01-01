package ma.jobconnect.core.candidature;

import jakarta.annotation.security.RolesAllowed;
import jakarta.ejb.EJB;
import ma.jobconnect.core.audit.Audited;
import jakarta.ejb.Stateless;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import ma.jobconnect.core.candidat.CandidatProfil;
import ma.jobconnect.core.offre.Offre;
import ma.jobconnect.core.offre.TypeCritere;

import java.util.List;

/** Dépôt de candidatures et contrôle des critères obligatoires (F-06, F-08, RM-02). */
@Stateless
@RolesAllowed("CANDIDAT")
public class CandidatureService {

    @PersistenceContext(unitName = "jobconnectPU")
    EntityManager em;

    @EJB
    AlerteService alertes;

    /**
     * Dépose une candidature.
     * RM-02 : si un critère obligatoire n'est pas rempli, la candidature est bloquée,
     * sauf si le recruteur la force avec une justification ; l'alerte part alors vers le manager.
     */
    @Audited
    public Candidature postuler(Long profilId, Long offreId, boolean forcer, String justification) {
        CandidatProfil profil = em.find(CandidatProfil.class, profilId);
        if (profil == null) {
            throw new IllegalArgumentException("Profil introuvable : " + profilId);
        }
        if (profil.isArchive()) {
            throw new IllegalStateException("Un profil archivé ne peut pas candidater");
        }
        Offre offre = em.find(Offre.class, offreId);
        if (offre == null) {
            throw new IllegalArgumentException("Offre introuvable : " + offreId);
        }

        List<TypeCritere> manquants = CriteresEvaluator.manquants(profil, offre);
        String justificationRetenue = null;
        if (!manquants.isEmpty()) {
            if (!forcer) {
                throw new CandidatureBloqueeException(manquants);
            }
            if (justification == null || justification.isBlank()) {
                throw new IllegalArgumentException("Une justification est obligatoire pour forcer une candidature");
            }
            justificationRetenue = justification;
            alertes.alerterManager(offre.getEntreprise().getNom(),
                    "Candidature forcée (profil " + profilId + ", offre " + offreId + ") : " + manquants);
        }

        Candidature candidature = new Candidature(profil, offre, justificationRetenue);
        em.persist(candidature);
        return candidature;
    }
}
