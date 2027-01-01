package ma.jobconnect.core.securite;

import jakarta.annotation.security.RolesAllowed;
import jakarta.ejb.EJB;
import jakarta.ejb.Stateless;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Objects;
import ma.jobconnect.core.admin.AccesRefuseException;
import ma.jobconnect.core.admin.Role;
import ma.jobconnect.core.admin.Utilisateur;
import ma.jobconnect.core.candidature.Candidature;
import ma.jobconnect.core.delegation.DelegationService;
import ma.jobconnect.core.delegation.Recruteur;

/**
 * Contrôle par propriété de la ressource (S-07) : un recruteur n'accède qu'aux candidatures
 * des offres de son entreprise, ou des offres qui lui sont déléguées (F-35).
 * Un refus renvoie une AccesRefuseException et est journalisé.
 */
@Stateless
public class ControleAccesService {

    @PersistenceContext(unitName = "jobconnectPU")
    EntityManager em;

    @EJB
    JournalAccesService journal;

    @EJB
    DelegationService delegations;

    @RolesAllowed("RECRUTEUR")
    public Candidature verifierAccesCandidature(Utilisateur acteur, Long candidatureId) {
        boolean recruteur = acteur != null && acteur.isActif() && acteur.possede(Role.RECRUTEUR);
        Candidature candidature = recruteur ? em.find(Candidature.class, candidatureId) : null;

        boolean autorise = candidature != null
                && (memeEntreprise(acteur, candidature) || delegue(acteur, candidature));
        if (!autorise) {
            String nom = acteur == null ? "anonyme" : acteur.getEmail();
            journal.refus(nom, "candidature " + candidatureId);
            throw new AccesRefuseException("Accès refusé à la candidature " + candidatureId);
        }
        return candidature;
    }

    private static boolean memeEntreprise(Utilisateur acteur, Candidature candidature) {
        return acteur.getEntreprise() != null
                && candidature.getOffre().getEntreprise() != null
                && Objects.equals(acteur.getEntreprise().getId(),
                        candidature.getOffre().getEntreprise().getId());
    }

    /** Vrai si une délégation active (F-35) donne ce recruteur sur l'offre de la candidature. */
    private boolean delegue(Utilisateur acteur, Candidature candidature) {
        List<Recruteur> recruteurs = em.createQuery(
                "SELECT r FROM Recruteur r WHERE r.email = :email", Recruteur.class)
                .setParameter("email", acteur.getEmail())
                .getResultList();
        return !recruteurs.isEmpty()
                && delegations.peutGerer(recruteurs.get(0).getId(),
                        candidature.getOffre().getId(), LocalDateTime.now());
    }
}
