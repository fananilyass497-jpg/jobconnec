package ma.jobconnect.core.securite;

import jakarta.annotation.security.RolesAllowed;
import jakarta.ejb.EJB;
import jakarta.ejb.Stateless;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import java.util.Objects;
import ma.jobconnect.core.admin.AccesRefuseException;
import ma.jobconnect.core.admin.Role;
import ma.jobconnect.core.admin.Utilisateur;
import ma.jobconnect.core.candidature.Candidature;

/**
 * Contrôle par propriété de la ressource (S-07) : un recruteur n'accède qu'aux candidatures
 * des offres de son entreprise. Un refus renvoie une AccesRefuseException et est journalisé.
 */
@Stateless
public class ControleAccesService {

    @PersistenceContext(unitName = "jobconnectPU")
    EntityManager em;

    @EJB
    JournalAccesService journal;

    // TODO : ajouter l'accès par délégation (F-35) une fois le lien Utilisateur / Recruteur arrêté.
    @RolesAllowed("RECRUTEUR")
    public Candidature verifierAccesCandidature(Utilisateur acteur, Long candidatureId) {
        boolean recruteur = acteur != null && acteur.isActif() && acteur.possede(Role.RECRUTEUR);
        Candidature candidature = recruteur ? em.find(Candidature.class, candidatureId) : null;

        boolean memeEntreprise = candidature != null
                && acteur.getEntreprise() != null
                && candidature.getOffre().getEntreprise() != null
                && Objects.equals(acteur.getEntreprise().getId(),
                        candidature.getOffre().getEntreprise().getId());

        if (!memeEntreprise) {
            String nom = acteur == null ? "anonyme" : acteur.getEmail();
            journal.refus(nom, "candidature " + candidatureId);
            throw new AccesRefuseException("Accès refusé à la candidature " + candidatureId);
        }
        return candidature;
    }
}
